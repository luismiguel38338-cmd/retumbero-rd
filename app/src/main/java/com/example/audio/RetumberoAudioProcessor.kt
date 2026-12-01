package com.example.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Custom real-time Media3 AudioProcessor providing:
 * - 10-band RBJ Biquad Equalizer (31 Hz .. 16 kHz)
 * - Software low-shelf Bass Boost & Retumbe punch
 * - Mid-Side Stereo Widening / Virtualizer fallback
 * - Night Dynamic Range Compressor & Soft-Clipping Limiter
 * - L/R Stereo Balance
 * - Live 36-band PCM spectrum emission for UI visualizers (no RECORD_AUDIO needed)
 */
@UnstableApi
class RetumberoAudioProcessor : BaseAudioProcessor() {

    private val bandFilters = Array(EQ_FREQUENCIES_HZ.size) { BiquadFilter() }
    private val bassShelfFilter = BiquadFilter()

    @Volatile private var eqState = EqualizerState()
    @Volatile private var effectsState = SoundEffectsState()
    @Volatile private var eqAlwaysActive = true
    @Volatile private var highQualityMode = true
    @Volatile private var fadeGain = 1f

    @Volatile private var nativeBassAvailable = false
    @Volatile private var nativeVirtualizerAvailable = false
    @Volatile private var nativeLoudnessAvailable = false

    private var currentSampleRate = 44100
    private var currentChannelCount = 2

    // Night compressor state
    private var compressorEnv = 0.0

    // Spectrum analyzer (36 bars from real PCM frames)
    private val spectrumSize = 36
    private val _spectrumFlow = MutableStateFlow(FloatArray(spectrumSize))
    val spectrumFlow: StateFlow<FloatArray> = _spectrumFlow.asStateFlow()

    private val fftWindowSize = 128
    private val pcmWindow = DoubleArray(fftWindowSize)
    private var pcmWindowIndex = 0
    private var lastSpectrumEmitTimeMs = 0L
    private val smoothedSpectrum = FloatArray(spectrumSize)

    // Precomputed cosine/sine tables for 36 frequency bins (logarithmically spaced)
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
        alwaysActive: Boolean,
        highQuality: Boolean,
    ) {
        eqState = equalizer
        effectsState = effects
        eqAlwaysActive = alwaysActive
        highQualityMode = highQuality
        recomputeFilters()
    }

    fun setFadeGain(gain: Float) {
        fadeGain = gain.coerceIn(0f, 1f)
    }

    fun clearSpectrum() {
        smoothedSpectrum.fill(0f)
        _spectrumFlow.value = FloatArray(spectrumSize)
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
        compressorEnv = 0.0
        pcmWindowIndex = 0
    }

    override fun onReset() {
        onFlush()
        clearSpectrum()
    }

    private fun recomputeFilters() {
        val eq = eqState
        val fx = effectsState
        val eqActive = eq.enabled || eqAlwaysActive
        val qValue = if (highQualityMode) 1.414 else 1.25

        for (i in EQ_FREQUENCIES_HZ.indices) {
            var gainDb = if (eqActive) eq.bandGainsDb.getOrElse(i) { 0f }.toDouble() else 0.0
            if (fx.retumbeMode) {
                gainDb += when (i) {
                    0 -> 4.5 // 31 Hz sub rumble
                    1 -> 4.0 // 62 Hz chest punch
                    2 -> 2.5 // 125 Hz warmth
                    7 -> 1.5 // 4 kHz clarity
                    8 -> 1.5 // 8 kHz sparkle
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

        // Software low-shelf bass boost (full strength if native BassBoost unavailable, subtle harmonic lift if native active)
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
        val channels = currentChannelCount

        // Compute per-block gains
        val balance = fx.balance.coerceIn(-1f, 1f)
        val leftGain = if (balance > 0f) (1f - balance).toDouble() else 1.0
        val rightGain = if (balance < 0f) (1f + balance).toDouble() else 1.0

        val surroundPct = if (fx.surroundEnabled) fx.surroundPercent else if (eq.enabled) eq.virtualizerPercent else 0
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
        val preampLinear = 10.0.pow(ampDb / 20.0) * fadeGain.toDouble()

        val nightComp = fx.nightCompressorEnabled
        val attackCoeff = exp(-1.0 / (0.005 * currentSampleRate))
        val releaseCoeff = exp(-1.0 / (0.120 * currentSampleRate))

        val eqOrEffectsActive = eq.enabled || eqAlwaysActive || fx.retumbeMode || fx.bassBoostEnabled

        val frameBytes = channels * 2
        val frameCount = remaining / frameBytes

        for (frame in 0 until frameCount) {
            if (channels == 2) {
                var l = inputBuffer.getShort().toDouble() / 32768.0
                var r = inputBuffer.getShort().toDouble() / 32768.0

                if (eqOrEffectsActive) {
                    for (b in bandFilters.indices) {
                        l = bandFilters[b].processSample(0, l)
                        r = bandFilters[b].processSample(1, r)
                    }
                    l = bassShelfFilter.processSample(0, l)
                    r = bassShelfFilter.processSample(1, r)
                }

                // Mid-Side Stereo Widening
                if (stereoWidth > 1.01) {
                    val mid = 0.5 * (l + r)
                    val side = 0.5 * (l - r) * stereoWidth
                    l = mid + side
                    r = mid - side
                }

                // Night Dynamic Range Compressor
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

                // Balance + Volume Amp / Fade + Soft Limiter
                l = softLimit(l * leftGain * preampLinear)
                r = softLimit(r * rightGain * preampLinear)

                feedAnalyzer((l + r) * 0.5)

                outputBuffer.putShort((l * 32767.0).toInt().coerceIn(-32768, 32767).toShort())
                outputBuffer.putShort((r * 32767.0).toInt().coerceIn(-32768, 32767).toShort())
            } else {
                var monoAccum = 0.0
                for (ch in 0 until channels) {
                    var s = inputBuffer.getShort().toDouble() / 32768.0
                    if (eqOrEffectsActive) {
                        for (b in bandFilters.indices) {
                            s = bandFilters[b].processSample(ch, s)
                        }
                        s = bassShelfFilter.processSample(ch, s)
                    }
                    val chGain = when (ch) {
                        0 -> leftGain
                        1 -> rightGain
                        else -> 1.0
                    }
                    s = softLimit(s * chGain * preampLinear)
                    monoAccum += s
                    outputBuffer.putShort((s * 32767.0).toInt().coerceIn(-32768, 32767).toShort())
                }
                feedAnalyzer(monoAccum / channels)
            }
        }

        // Copy any trailing odd bytes if present
        while (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer.get())
        }
        outputBuffer.flip()
    }

    private fun softLimit(sample: Double): Double {
        return if (abs(sample) > 0.85) {
            tanh(sample)
        } else {
            sample
        }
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
            // Logarithmic perceptual scaling for punchy visualizer bars
            val scaled = ((kotlin.math.ln(1.0 + mag * 18.0)) / 2.2).toFloat().coerceIn(0.04f, 1.0f)
            val prev = smoothedSpectrum[bin]
            val smooth = if (scaled > prev) prev * 0.35f + scaled * 0.65f else prev * 0.72f + scaled * 0.28f
            smoothedSpectrum[bin] = smooth
            next[bin] = smooth
        }
        _spectrumFlow.value = next
    }
}
