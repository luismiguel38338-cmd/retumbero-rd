package com.example.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.example.model.AppSettings
import com.example.model.EQ_FREQUENCIES_HZ
import com.example.model.EQ_PRO_FREQUENCIES_HZ
import com.example.model.EqualizerState
import com.example.model.SoundEffectsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Procesador de audio Media3 en tiempo real:
 * - Ecualizador RBJ Biquad de 10 bandas o Modo PRO de 31 bandas ISO con rampas suaves
 * - Bypass maestro real cuando el ecualizador está apagado (sonido 100% original)
 * - Bass Boost, Subwoofer (30-60 Hz), Modo Retumbe, Envolvente M/S y Modo Pista (OOPS L-R)
 * - Compresor nocturno + Nivelador + Limitador suave protector de bocinas + Volumen seguro
 * - Emisión de espectro de 36 bandas y pulso de bajos (20-120 Hz) para animaciones
 */
@UnstableApi
class RetumberoAudioProcessor : BaseAudioProcessor() {

    private val bandFilters = Array(EQ_FREQUENCIES_HZ.size) { BiquadFilter() }
    private val proBandFilters = Array(EQ_PRO_FREQUENCIES_HZ.size) { BiquadFilter() }
    private val bassShelfFilter = BiquadFilter()
    private val subShelfFilter = BiquadFilter()

    @Volatile private var eqState = EqualizerState()
    @Volatile private var effectsState = SoundEffectsState()
    @Volatile private var appSettings = AppSettings()
    @Volatile private var fadeGain = 1f
    @Volatile private var currentTrackGainLinear = 1.0

    @Volatile private var nativeBassAvailable = false
    @Volatile private var nativeVirtualizerAvailable = false
    @Volatile private var nativeLoudnessAvailable = false

    private var currentSampleRate = 44100
    private var currentChannelCount = 2

    private var compressorEnv = 0.0
    private var smoothedPreampLinear = 1.0
    private var vocalLowPreserveState = 0.0
    private var peakDangerHoldCount = 0
    private var lastDangerEmitMs = 0L

    private val _dangerousLevelFlow = MutableStateFlow(false)
    val dangerousLevelFlow: StateFlow<Boolean> = _dangerousLevelFlow.asStateFlow()

    private val spectrumSize = 36
    private val _spectrumFlow = MutableStateFlow(FloatArray(spectrumSize))
    val spectrumFlow: StateFlow<FloatArray> = _spectrumFlow.asStateFlow()

    // Pulso exclusivo de bajos (20–120 Hz) para mover bocinas animadas en vivo
    private val _bassPunchFlow = MutableStateFlow(0f)
    val bassPunchFlow: StateFlow<Float> = _bassPunchFlow.asStateFlow()

    private val fftWindowSize = 128
    private val pcmWindow = DoubleArray(fftWindowSize)
    private var pcmWindowIndex = 0
    private var lastSpectrumEmitTimeMs = 0L
    private val smoothedSpectrum = FloatArray(spectrumSize)

    private val cosTable = Array(spectrumSize) { DoubleArray(fftWindowSize) }
    private val sinTable = Array(spectrumSize) { DoubleArray(fftWindowSize) }
    private var tablesSampleRate = 0

    fun setHardwareCapabilities(
        bassSupported: Boolean,
        virtualizerSupported: Boolean,
        loudnessSupported: Boolean,
    ) {
        nativeBassAvailable = bassSupported
        nativeVirtualizerAvailable = virtualizerSupported
        nativeLoudnessAvailable = loudnessSupported
        recomputeFilters()
    }

    fun updateSettings(
        equalizer: EqualizerState,
        effects: SoundEffectsState,
        settings: AppSettings,
    ) {
        eqState = equalizer
        effectsState = effects
        appSettings = settings
        val smooth = settings.smoothEqTransitions
        bandFilters.forEach { it.setSmoothTransitions(smooth) }
        proBandFilters.forEach { it.setSmoothTransitions(smooth) }
        bassShelfFilter.setSmoothTransitions(smooth)
        subShelfFilter.setSmoothTransitions(smooth)
        recomputeFilters()
    }

    fun setTrackReplayGainLinear(linear: Float) {
        currentTrackGainLinear = linear.toDouble().coerceIn(0.4, 2.2)
    }

    fun setFadeGain(gain: Float) {
        fadeGain = gain.coerceIn(0f, 1f)
    }

    fun clearSpectrum() {
        smoothedSpectrum.fill(0f)
        _spectrumFlow.value = FloatArray(spectrumSize)
        _bassPunchFlow.value = 0f
        _dangerousLevelFlow.value = false
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioProcessor.AudioFormat.NOT_SET
        }
        currentSampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8000)
        currentChannelCount = inputAudioFormat.channelCount.coerceIn(1, 8)
        recomputeFilters()
        buildAnalyzerTables(currentSampleRate)
        return inputAudioFormat
    }

    override fun onFlush() {
        bandFilters.forEach { it.reset() }
        proBandFilters.forEach { it.reset() }
        bassShelfFilter.reset()
        subShelfFilter.reset()
        compressorEnv = 0.0
        vocalLowPreserveState = 0.0
        pcmWindowIndex = 0
        peakDangerHoldCount = 0
    }

    override fun onReset() {
        onFlush()
        clearSpectrum()
    }

    private fun recomputeFilters() {
        val eq = eqState
        val fx = effectsState
        val masterActive = eq.enabled
        val q10 = if (appSettings.highAudioQuality) 1.414 else 1.25
        val q31 = 4.3

        for (i in EQ_FREQUENCIES_HZ.indices) {
            var gainDb = if (masterActive) eq.bandGainsDb.getOrElse(i) { 0f }.toDouble() else 0.0
            if (masterActive && fx.retumbeMode) {
                gainDb += when (i) {
                    0 -> 4.5
                    1 -> 4.0
                    2 -> 2.5
                    7 -> 1.5
                    8 -> 1.5
                    else -> 0.0
                }
            }
            bandFilters[i].configurePeaking(
                sampleRate = currentSampleRate,
                centerFreqHz = EQ_FREQUENCIES_HZ[i].toDouble(),
                q = q10,
                gainDb = gainDb.coerceIn(-15.0, 15.0),
            )
        }

        for (i in EQ_PRO_FREQUENCIES_HZ.indices) {
            var gainDb = if (masterActive && eq.isProMode) eq.proBandGainsDb.getOrElse(i) { 0f }.toDouble() else 0.0
            if (masterActive && eq.isProMode && fx.retumbeMode) {
                gainDb += when {
                    i <= 6 -> 4.2
                    i in 7..10 -> 2.2
                    i in 22..27 -> 1.4
                    else -> 0.0
                }
            }
            proBandFilters[i].configurePeaking(
                sampleRate = currentSampleRate,
                centerFreqHz = EQ_PRO_FREQUENCIES_HZ[i].toDouble(),
                q = q31,
                gainDb = gainDb.coerceIn(-15.0, 15.0),
            )
        }

        val effectiveBassPct = if (!masterActive) {
            0
        } else {
            when {
                fx.retumbeMode -> max(fx.bassBoostPercent, 95)
                fx.bassBoostEnabled -> fx.bassBoostPercent
                else -> eq.bassBoostPercent
            }
        }
        val bassScale = if (nativeBassAvailable) 0.35 else 1.0
        val bassDb = (effectiveBassPct / 100.0) * 9.5 * bassScale
        bassShelfFilter.configureLowShelf(
            sampleRate = currentSampleRate,
            shelfFreqHz = 85.0,
            slope = 0.75,
            gainDb = bassDb,
        )

        val subDb = if (masterActive && fx.subwooferMode) {
            (fx.subwooferLevelPercent.coerceIn(0, 100) / 100.0) * 10.5
        } else {
            0.0
        }
        subShelfFilter.configureLowShelf(
            sampleRate = currentSampleRate,
            shelfFreqHz = 48.0,
            slope = 0.85,
            gainDb = subDb,
        )
    }

    private fun buildAnalyzerTables(sampleRate: Int) {
        if (tablesSampleRate == sampleRate) return
        tablesSampleRate = sampleRate
        val minFreq = 35.0
        val maxFreq = min(14000.0, sampleRate * 0.45)
        for (bin in 0 until spectrumSize) {
            val frac = bin.toDouble() / (spectrumSize - 1)
            val freq = minFreq * (maxFreq / minFreq).pow(frac)
            val omega = 2.0 * PI * freq / sampleRate
            for (n in 0 until fftWindowSize) {
                val hann = 0.5 * (1.0 - cos(2.0 * PI * n / (fftWindowSize - 1)))
                cosTable[bin][n] = cos(omega * n) * hann
                sinTable[bin][n] = sin(omega * n) * hann
            }
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val outputBuffer = replaceOutputBuffer(remaining)
        val fx = effectsState
        val eq = eqState
        val s = appSettings
        val channels = currentChannelCount
        val masterActive = eq.enabled
        val useProFilters = masterActive && eq.isProMode

        val balance = if (masterActive) fx.balance.coerceIn(-1f, 1f) else 0f
        val leftGain = if (balance > 0f) (1f - balance).toDouble() else 1.0
        val rightGain = if (balance < 0f) (1f + balance).toDouble() else 1.0

        val surroundPct = if (!masterActive) {
            0
        } else if (fx.surroundEnabled) {
            fx.surroundPercent
        } else {
            eq.virtualizerPercent
        }
        val stereoWidth = if (nativeVirtualizerAvailable) {
            1.0 + (surroundPct / 100.0) * 0.25
        } else {
            1.0 + (surroundPct / 100.0) * 0.85
        }

        val ampDb = if (!masterActive) {
            0.0
        } else {
            when {
                fx.retumbeMode -> 4.5 + (fx.volumeAmpPercent / 100.0) * 3.5
                fx.volumeAmpEnabled -> (fx.volumeAmpPercent / 100.0) * (if (nativeLoudnessAvailable) 2.5 else 6.5)
                else -> 0.0
            }
        }
        val evenGain = if (s.evenVolumeEnabled) currentTrackGainLinear else 1.0
        val safeCap = (s.safeVolumeLimitPercent.coerceIn(50, 100) / 100.0)
        val targetPreamp = 10.0.pow(ampDb / 20.0) * fadeGain.toDouble() * evenGain * safeCap

        val vocalMix = if (masterActive && fx.vocalRemoverEnabled && channels == 2) {
            (fx.vocalRemoverPercent.coerceIn(0, 100) / 100.0)
        } else {
            0.0
        }
        // Coeficiente pasa-bajos ~135 Hz para conservar bombo y bajo al cancelar voz central
        val lowPassAlpha = (2.0 * PI * 135.0 / currentSampleRate).coerceIn(0.005, 0.25)

        val nightComp = masterActive && fx.nightCompressorEnabled
        val attackCoeff = exp(-1.0 / (0.005 * currentSampleRate))
        val releaseCoeff = exp(-1.0 / (0.120 * currentSampleRate))
        val protectSpeakers = s.speakerProtection
        val warnEnabled = s.dangerousLevelWarning
        val smoothGainSlew = if (s.smoothEqTransitions) 0.004 else 1.0

        val frameBytes = channels * 2
        val frameCount = remaining / frameBytes
        var blockDangerHits = 0

        for (frame in 0 until frameCount) {
            smoothedPreampLinear += (targetPreamp - smoothedPreampLinear) * smoothGainSlew

            if (masterActive) {
                if (useProFilters) {
                    for (b in proBandFilters.indices) proBandFilters[b].stepRamp(true)
                } else {
                    for (b in bandFilters.indices) bandFilters[b].stepRamp(true)
                }
                bassShelfFilter.stepRamp(true)
                subShelfFilter.stepRamp(true)
            }

            if (channels == 2) {
                var l = inputBuffer.getShort().toDouble() / 32768.0
                var r = inputBuffer.getShort().toDouble() / 32768.0

                if (masterActive) {
                    if (vocalMix > 0.01) {
                        val monoMid = 0.5 * (l + r)
                        vocalLowPreserveState += lowPassAlpha * (monoMid - vocalLowPreserveState)
                        val sideDiff = (l - r) * 0.85
                        val pistaSample = sideDiff + vocalLowPreserveState * 0.55
                        l = l * (1.0 - vocalMix) + pistaSample * vocalMix
                        r = r * (1.0 - vocalMix) + pistaSample * vocalMix
                    }

                    if (useProFilters) {
                        for (b in proBandFilters.indices) {
                            l = proBandFilters[b].processSample(0, l)
                            r = proBandFilters[b].processSample(1, r)
                        }
                    } else {
                        for (b in bandFilters.indices) {
                            l = bandFilters[b].processSample(0, l)
                            r = bandFilters[b].processSample(1, r)
                        }
                    }
                    l = bassShelfFilter.processSample(0, l)
                    r = bassShelfFilter.processSample(1, r)
                    l = subShelfFilter.processSample(0, l)
                    r = subShelfFilter.processSample(1, r)

                    if (stereoWidth > 1.01 && vocalMix < 0.5) {
                        val mid = 0.5 * (l + r)
                        val side = 0.5 * (l - r) * stereoWidth
                        l = mid + side
                        r = mid - side
                    }

                    if (nightComp) {
                        val peak = max(abs(l), abs(r))
                        compressorEnv = if (peak > compressorEnv) {
                            attackCoeff * compressorEnv + (1.0 - attackCoeff) * peak
                        } else {
                            releaseCoeff * compressorEnv + (1.0 - releaseCoeff) * peak
                        }
                        val threshold = 0.14
                        val compGain = if (compressorEnv > threshold) {
                            val over = compressorEnv / threshold
                            (1.0 / over.pow(0.72)) * 1.45
                        } else {
                            1.45
                        }
                        l *= compGain
                        r *= compGain
                    }
                }

                val preLimitL = l * leftGain * smoothedPreampLinear
                val preLimitR = r * rightGain * smoothedPreampLinear
                if (max(abs(preLimitL), abs(preLimitR)) > 0.96) {
                    blockDangerHits++
                }

                l = applyProtectionLimiter(preLimitL, protectSpeakers, safeCap)
                r = applyProtectionLimiter(preLimitR, protectSpeakers, safeCap)

                feedAnalyzer((l + r) * 0.5)

                outputBuffer.putShort((l * 32767.0).toInt().coerceIn(-32768, 32767).toShort())
                outputBuffer.putShort((r * 32767.0).toInt().coerceIn(-32768, 32767).toShort())
            } else {
                var monoAccum = 0.0
                for (ch in 0 until channels) {
                    var sIn = inputBuffer.getShort().toDouble() / 32768.0
                    if (masterActive) {
                        if (useProFilters) {
                            for (b in proBandFilters.indices) {
                                sIn = proBandFilters[b].processSample(ch, sIn)
                            }
                        } else {
                            for (b in bandFilters.indices) {
                                sIn = bandFilters[b].processSample(ch, sIn)
                            }
                        }
                        sIn = bassShelfFilter.processSample(ch, sIn)
                        sIn = subShelfFilter.processSample(ch, sIn)
                    }
                    val chGain = when (ch) {
                        0 -> leftGain
                        1 -> rightGain
                        else -> 1.0
                    }
                    val preLimit = sIn * chGain * smoothedPreampLinear
                    if (abs(preLimit) > 0.96) blockDangerHits++
                    val sOut = applyProtectionLimiter(preLimit, protectSpeakers, safeCap)
                    monoAccum += sOut
                    outputBuffer.putShort((sOut * 32767.0).toInt().coerceIn(-32768, 32767).toShort())
                }
                feedAnalyzer(monoAccum / channels)
            }
        }

        val now = System.currentTimeMillis()
        if (!warnEnabled) {
            _dangerousLevelFlow.value = false
            peakDangerHoldCount = 0
        } else if (blockDangerHits > (frameCount / 16).coerceAtLeast(4)) {
            peakDangerHoldCount = (peakDangerHoldCount + 1).coerceAtMost(20)
            if (peakDangerHoldCount >= 3) {
                lastDangerEmitMs = now
                _dangerousLevelFlow.value = true
            }
        } else {
            peakDangerHoldCount = (peakDangerHoldCount - 1).coerceAtLeast(0)
            if (now - lastDangerEmitMs > 1800L && _dangerousLevelFlow.value) {
                _dangerousLevelFlow.value = false
            }
        }

        while (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer.get())
        }
        outputBuffer.flip()
    }

    private fun applyProtectionLimiter(sample: Double, protect: Boolean, safeCap: Double): Double {
        val ceiling = if (protect) min(0.94, safeCap) else safeCap
        val knee = ceiling * 0.80
        val mag = abs(sample)
        if (mag <= knee) return sample
        if (!protect) return sample.coerceIn(-ceiling, ceiling)
        val sign = if (sample >= 0.0) 1.0 else -1.0
        val excess = (mag - knee) / (ceiling - knee).coerceAtLeast(0.05)
        val compressed = knee + (ceiling - knee) * tanh(excess)
        return (sign * compressed).coerceIn(-ceiling, ceiling)
    }

    private fun feedAnalyzer(sample: Double) {
        pcmWindow[pcmWindowIndex++] = sample
        if (pcmWindowIndex >= fftWindowSize) {
            pcmWindowIndex = 0
            val now = System.currentTimeMillis()
            if (now - lastSpectrumEmitTimeMs >= 32L) {
                lastSpectrumEmitTimeMs = now
                computeAndEmitSpectrum()
            }
        }
    }

    private fun computeAndEmitSpectrum() {
        val next = FloatArray(spectrumSize)
        val norm = 2.0 / fftWindowSize
        var bassAccum = 0f
        val bassBins = 6
        for (bin in 0 until spectrumSize) {
            var re = 0.0
            var im = 0.0
            val cRow = cosTable[bin]
            val sRow = sinTable[bin]
            for (n in 0 until fftWindowSize) {
                val x = pcmWindow[n]
                re += x * cRow[n]
                im -= x * sRow[n]
            }
            val mag = sqrt(re * re + im * im) * norm
            val scaled = (ln(1.0 + mag * 18.0) / 2.2).toFloat().coerceIn(0.04f, 1.0f)
            val prev = smoothedSpectrum[bin]
            val smooth = if (scaled > prev) prev * 0.35f + scaled * 0.65f else prev * 0.72f + scaled * 0.28f
            smoothedSpectrum[bin] = smooth
            next[bin] = smooth
            if (bin < bassBins) {
                bassAccum += smooth
            }
        }
        _spectrumFlow.value = next
        _bassPunchFlow.value = ((bassAccum / bassBins) * 1.15f).coerceIn(0f, 1f)
    }
}
