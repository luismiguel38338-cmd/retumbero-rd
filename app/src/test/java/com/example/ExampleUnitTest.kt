package com.example

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import com.example.audio.BiquadFilter
import com.example.audio.HeadsetTapAction
import com.example.audio.RetumberoAudioProcessor
import com.example.audio.classifyHeadsetTapCount
import com.example.audio.computeRta31AdviceAndCurve
import com.example.model.AppSettings
import com.example.model.EQ_FREQUENCIES_HZ
import com.example.model.EQ_MAX_DB
import com.example.model.EQ_MIN_DB
import com.example.model.EQ_PRO_FREQUENCIES_HZ
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.SleepTimerOption
import com.example.model.SortOption
import com.example.model.SoundEffectsState
import com.example.model.computeMiniEqBandsFrom10
import com.example.model.downsample31To10
import com.example.model.interpolate10To31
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
        assertEquals(31, EQ_PRO_FREQUENCIES_HZ.size)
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
            equalizer = EqualizerState(
                enabled = false,
                preset = EqPreset.HEAVY_BASS,
                bandGainsDb = EqPreset.HEAVY_BASS.gainsDb,
                isProMode = true,
                proBandGainsDb = List(31) { 10f },
            ),
            effects = SoundEffectsState(
                retumbeMode = true,
                bassBoostEnabled = true,
                surroundEnabled = true,
                reverbEnabled = true,
                volumeAmpEnabled = true,
                nightCompressorEnabled = true,
                subwooferMode = true,
                vocalRemoverEnabled = true,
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

    @Test
    fun interpolate_and_downsample_roundtrip_preserves_anchor_bands() {
        val original10 = EqPreset.CUSTOM.gainsDb
        val pro31 = interpolate10To31(original10)
        assertEquals(31, pro31.size)
        pro31.forEach { g ->
            assertTrue(g in EQ_MIN_DB..EQ_MAX_DB)
        }
        val back10 = downsample31To10(pro31)
        assertEquals(10, back10.size)
        for (i in original10.indices) {
            assertEquals("Anchor band $i mismatch", original10[i], back10[i], 0.25f)
        }
    }

    @Test
    fun mini_eq_computes_5_macro_averages() {
        val gains = listOf(8f, 6f, 4f, 2f, 0f, -2f, 2f, 4f, 6f, 8f)
        val mini = computeMiniEqBandsFrom10(gains)
        assertEquals(listOf(7f, 3f, -1f, 3f, 7f), mini)
    }

    @Test
    fun pro_31_band_eq_boosts_1khz_band_when_enabled() {
        val processor = RetumberoAudioProcessor()
        processor.configure(AudioProcessor.AudioFormat(48000, 2, C.ENCODING_PCM_16BIT))
        processor.flush()

        val proGains = MutableList(31) { 0f }
        proGains[17] = 12f // 1000 Hz en 31 bandas ISO
        processor.updateSettings(
            equalizer = EqualizerState(
                enabled = true,
                preset = EqPreset.CUSTOM,
                bandGainsDb = List(10) { 0f },
                isProMode = true,
                proBandGainsDb = proGains,
                bassBoostPercent = 0,
                virtualizerPercent = 0,
            ),
            effects = SoundEffectsState(
                retumbeMode = false,
                bassBoostEnabled = false,
                surroundEnabled = false,
                reverbEnabled = false,
                volumeAmpEnabled = false,
                nightCompressorEnabled = false,
                subwooferMode = false,
                vocalRemoverEnabled = false,
            ),
            settings = AppSettings(
                speakerProtection = false,
                safeVolumeLimitPercent = 100,
                smoothEqTransitions = false,
            ),
        )

        val frames = 1536
        val inBuf = ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val sample = (4000.0 * sin(2.0 * Math.PI * 1000.0 * i / 48000.0)).toInt().toShort()
            inBuf.putShort(sample)
            inBuf.putShort(sample)
        }
        inBuf.flip()

        processor.queueInput(inBuf)
        val outBuf = processor.output.order(ByteOrder.LITTLE_ENDIAN)
        var peakOut = 0
        var idx = 0
        while (outBuf.remaining() >= 4) {
            val l = abs(outBuf.short.toInt())
            outBuf.short // R
            if (idx > 512) {
                peakOut = maxOf(peakOut, l)
            }
            idx++
        }
        assertTrue("Expected 31-band PRO 1kHz boost > 10000, was $peakOut", peakOut > 10000)
    }

    @Test
    fun vocal_remover_cancels_centered_midrange_signal() {
        val processor = RetumberoAudioProcessor()
        processor.configure(AudioProcessor.AudioFormat(44100, 2, C.ENCODING_PCM_16BIT))
        processor.flush()
        processor.updateSettings(
            equalizer = EqualizerState(
                enabled = true,
                preset = EqPreset.FLAT,
                bandGainsDb = EqPreset.FLAT.gainsDb,
                bassBoostPercent = 0,
                virtualizerPercent = 0,
            ),
            effects = SoundEffectsState(
                retumbeMode = false,
                bassBoostEnabled = false,
                surroundEnabled = false,
                reverbEnabled = false,
                volumeAmpEnabled = false,
                nightCompressorEnabled = false,
                subwooferMode = false,
                vocalRemoverEnabled = true,
                vocalRemoverPercent = 100,
            ),
            settings = AppSettings(
                speakerProtection = false,
                safeVolumeLimitPercent = 100,
                smoothEqTransitions = false,
            ),
        )

        val frames = 1024
        val inBuf = ByteBuffer.allocateDirect(frames * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val sample = (16000.0 * sin(2.0 * Math.PI * 1200.0 * i / 44100.0)).toInt().toShort()
            inBuf.putShort(sample)
            inBuf.putShort(sample)
        }
        inBuf.flip()

        processor.queueInput(inBuf)
        val outBuf = processor.output.order(ByteOrder.LITTLE_ENDIAN)
        var peakOut = 0
        var idx = 0
        while (outBuf.remaining() >= 4) {
            val l = abs(outBuf.short.toInt())
            outBuf.short
            if (idx > 256) {
                peakOut = maxOf(peakOut, l)
            }
            idx++
        }
        assertTrue("Centered 1.2kHz vocal must be strongly attenuated (< 2500), was $peakOut", peakOut < 2500)
    }

    @Test
    fun headset_multi_tap_classifier_maps_1_2_3_taps() {
        assertEquals(HeadsetTapAction.PLAY_PAUSE, classifyHeadsetTapCount(1))
        assertEquals(HeadsetTapAction.NEXT_TRACK, classifyHeadsetTapCount(2))
        assertEquals(HeadsetTapAction.PREVIOUS_TRACK, classifyHeadsetTapCount(3))
        assertEquals(HeadsetTapAction.PREVIOUS_TRACK, classifyHeadsetTapCount(4))
    }

    @Test
    fun rta_advice_returns_at_most_3_tips_and_31_bounded_gains() {
        val measured = List(31) { idx -> if (idx < 6) 0.95f else 0.10f }
        val current = List(31) { 0f }
        val (advice, suggested) = computeRta31AdviceAndCurve(measured, current)
        assertTrue("Expected <= 3 tips, got ${advice.size}", advice.size in 1..3)
        assertEquals(31, suggested.size)
        suggested.forEach { g ->
            assertTrue("Gain out of bounds: $g", g in EQ_MIN_DB..EQ_MAX_DB)
        }
    }

    @Test
    fun sort_options_and_sleep_timer_options_cover_all_entries() {
        assertEquals(6, SortOption.entries.size)
        assertEquals(6, SleepTimerOption.entries.size)
        assertEquals(0, SleepTimerOption.OFF.minutes)
        assertTrue(SleepTimerOption.MIN_60.minutes == 60)
    }
}
