package com.example.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.example.model.AppSettings
import com.example.model.EQ_FREQUENCIES_HZ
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
 * Real-time Media3 AudioProcessor providing:
 * - True-bypass 10-band RBJ Biquad Equalizer (31 Hz .. 16 kHz) with smooth ramping
 * - Low-shelf Bass Boost, Subwoofer extreme sub-bass (30-60 Hz), and Retumbe punch
 * - Mid-Side Stereo Widening / Virtualizer
 * - Night Dynamic Range Compressor + Even Volume (ReplayGain-style) leveling
 * - Speaker Protection soft-knee limiter + Safe Volume ceiling + Dangerous Level monitor
 * - Live 36-band PCM spectrum emission for UI visualizers
 */
@UnstableApi
class RetumberoAudioProcessor : BaseAudioProcessor() {

    private val bandFilters = Array(EQ_FREQUENCIES_HZ.size) { BiquadFilter() }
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
    private var peakDangerHoldCount = 0
    private var lastDangerEmitMs = 0L

    private val _dangerousLevelFlow = MutableStateFlow(false)
    val dangerousLevelFlow: StateFlow<Boolean> = _dangerousLevelFlow.asStateFlow()

    private val spectrumSize = 36
    private val _spectrumFlow = MutableStateFlow(FloatArray(spectrumSize))
    val spectrumFlow: StateFlow<FloatArray> = _spectrumFlow.asStateFlow()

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
        bassShelfFilter.reset()
        subShelfFilter.reset()
        compressorEnv = 0.0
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
        val qValue = if (appSettings.highAudioQuality) 1.414 else 1.25

        for (i in EQ_FREQUENCIES_HZ.indices) {
            var gainDb = if (eq.enabled) eq.bandGainsDb.getOrElse(i) { 0f }.toDouble() else 0.0
            if (fx.retumbeMode) {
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
                q = qValue,
                gainDb = gainDb.coerceIn(-15.0, 15.0),
            )
        }

        val effectiveBassPct = when {
            fx.retumbeMode -> max(fx.bassBoostPercent, 95)
            fx.bassBoostEnabled -> fx.bassBoostPercent
            eq.enabled -> eq.bassBoostPercent
            else -> 0
        }
        val bassScale = if (nativeBassAvailable) 0.35 else 1.0
        val bassDb = (effectiveBassPct / 100.0) * 9.5 * bassScale
        bassShelfFilter.configureLowShelf(
            sampleRate = currentSampleRate,
            shelfFreqHz = 85.0,
            slope = 0.75,
            gainDb = bassDb,
        )

        val subDb = if (fx.subwooferMode) {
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
        val minFreq = 45.0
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

        val balance = fx.balance.coerceIn(-1f, 1f)
        val leftGain = if (balance > 0f) (1f - balance).toDouble() else 1.0
        val rightGain = if (balance < 0f) (1f + balance).toDouble() else 1.0

        val surroundPct = if (fx.surroundEnabled) {
            fx.surroundPercent
        } else if (eq.enabled) {
            eq.virtualizerPercent
        } else {
            0
        }
        val stereoWidth = if (nativeVirtualizerAvailable) {
            1.0 + (surroundPct / 100.0) * 0.25
        } else {
            1.0 + (surroundPct / 100.0) * 0.85
        }

        val ampDb = when {
            fx.retumbeMode -> 4.5 + (fx.volumeAmpPercent / 100.0) * 3.5
            fx.volumeAmpEnabled -> (fx.volumeAmpPercent / 100.0) * (if (nativeLoudnessAvailable) 2.5 else 6.5)
            else -> 0.0
        }
        val evenGain = if (s.evenVolumeEnabled) currentTrackGainLinear else 1.0
        val safeCap = (s.safeVolumeLimitPercent.coerceIn(50, 100) / 100.0)
        val targetPreamp = 10.0.pow(ampDb / 20.0) * fadeGain.toDouble() * evenGain * safeCap

        val nightComp = fx.nightCompressorEnabled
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

            for (b in bandFilters.indices) bandFilters[b].stepRamp(true)
            bassShelfFilter.stepRamp(true)
            subShelfFilter.stepRamp(true)

            if (channels == 2) {
                var l = inputBuffer.getShort().toDouble() / 32768.0
                var r = inputBuffer.getShort().toDouble() / 32768.0

                for (b in bandFilters.indices) {
                    l = bandFilters[b].processSample(0, l)
                    r = bandFilters[b].processSample(1, r)
                }
                l = bassShelfFilter.processSample(0, l)
                r = bassShelfFilter.processSample(1, r)
                l = subShelfFilter.processSample(0, l)
                r = subShelfFilter.processSample(1, r)

                if (stereoWidth > 1.01) {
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
                    for (b in bandFilters.indices) {
                        sIn = bandFilters[b].processSample(ch, sIn)
                    }
                    sIn = bassShelfFilter.processSample(ch, sIn)
                    sIn = subShelfFilter.processSample(ch, sIn)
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
        }
        _spectrumFlow.value = next
    }
}
