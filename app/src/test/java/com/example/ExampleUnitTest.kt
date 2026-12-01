package com.example

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import com.example.audio.BiquadFilter
import com.example.audio.RetumberoAudioProcessor
import com.example.model.AppSettings
import com.example.model.EQ_FREQUENCIES_HZ
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.SoundEffectsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.sin

class ExampleUnitTest {
    @Test
    fun all_presets_have_10_bands() {
        assertEquals(10, EQ_FREQUENCIES_HZ.size)
        EqPreset.entries.forEach { preset ->
            assertEquals(10, preset.gainsDb.size)
        }
    }

    @Test
    fun biquad_peaking_boosts_target_frequency() {
        val sampleRate = 48000
        val filter = BiquadFilter()
        filter.setSmoothTransitions(false)
        filter.configurePeaking(sampleRate, 1000.0, 1.414, 12.0)

        var peakOut = 0.0
        for (i in 0 until 2048) {
            val input = 0.25 * sin(2.0 * Math.PI * 1000.0 * i / sampleRate)
            val output = filter.processSample(0, input)
            if (i > 512) {
                peakOut = maxOf(peakOut, abs(output))
            }
        }
        assertTrue("Expected 1kHz boost > 0.75, was $peakOut", peakOut > 0.75)
    }

    @Test
    fun heavy_bass_preset_boosts_low_bands() {
        val heavyBass = EqPreset.HEAVY_BASS.gainsDb
        assertTrue(heavyBass[0] > 0f && heavyBass[1] > 0f)
        assertEquals(0f, EqPreset.FLAT.gainsDb.maxOf { abs(it) }, 0.001f)
    }

    @Test
    fun equalizer_disabled_and_flat_fx_preserves_original_audio() {
        val processor = RetumberoAudioProcessor()
        processor.configure(AudioProcessor.AudioFormat(44100, 2, C.ENCODING_PCM_16BIT))
        processor.flush()
        processor.updateSettings(
            equalizer = EqualizerState(enabled = false, preset = EqPreset.HEAVY_BASS, bandGainsDb = EqPreset.HEAVY_BASS.gainsDb),
            effects = SoundEffectsState(
                retumbeMode = false,
                bassBoostEnabled = false,
                surroundEnabled = false,
                reverbEnabled = false,
                volumeAmpEnabled = false,
                nightCompressorEnabled = false,
                subwooferMode = false,
            ),
            settings = AppSettings(
                speakerProtection = false,
                safeVolumeLimitPercent = 100,
                smoothEqTransitions = false,
            ),
        )

        val frames = 128
        val inBuf = ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.LITTLE_ENDIAN)
        val inputSamples = ShortArray(frames * 2)
        for (i in 0 until frames) {
            val sample = (12000.0 * sin(2.0 * Math.PI * 440.0 * i / 44100.0)).toInt().toShort()
            inputSamples[i * 2] = sample
            inputSamples[i * 2 + 1] = sample
            inBuf.putShort(sample)
            inBuf.putShort(sample)
        }
        inBuf.flip()

        processor.queueInput(inBuf)
        val outBuf = processor.output.order(ByteOrder.LITTLE_ENDIAN)
        var maxDiff = 0
        for (i in 0 until frames * 2) {
            val outSample = outBuf.short.toInt()
            maxDiff = maxOf(maxDiff, abs(outSample - inputSamples[i].toInt()))
        }
        assertTrue("Bypassed audio should match input closely, maxDiff=$maxDiff", maxDiff <= 3)
        assertFalse(processor.dangerousLevelFlow.value)
    }

    @Test
    fun speaker_protection_limits_overdriven_signal() {
        val processor = RetumberoAudioProcessor()
        processor.configure(AudioProcessor.AudioFormat(48000, 2, C.ENCODING_PCM_16BIT))
        processor.flush()
        processor.updateSettings(
            equalizer = EqualizerState(enabled = true, preset = EqPreset.HEAVY_BASS, bandGainsDb = EqPreset.HEAVY_BASS.gainsDb),
            effects = SoundEffectsState(
                retumbeMode = true,
                bassBoostEnabled = true,
                bassBoostPercent = 100,
                volumeAmpEnabled = true,
                volumeAmpPercent = 100,
            ),
            settings = AppSettings(
                speakerProtection = true,
                dangerousLevelWarning = true,
                smoothEqTransitions = false,
                safeVolumeLimitPercent = 100,
            ),
        )

        val frames = 512
        val inBuf = ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val sample = (30000.0 * sin(2.0 * Math.PI * 60.0 * i / 48000.0)).toInt().toShort()
            inBuf.putShort(sample)
            inBuf.putShort(sample)
        }
        inBuf.flip()

        processor.queueInput(inBuf)
        val outBuf = processor.output.order(ByteOrder.LITTLE_ENDIAN)
        var peakOut = 0
        while (outBuf.remaining() >= 2) {
            peakOut = maxOf(peakOut, abs(outBuf.short.toInt()))
        }
        assertTrue("Limiter must keep output <= 32767, was $peakOut", peakOut <= 32767)
    }
}
