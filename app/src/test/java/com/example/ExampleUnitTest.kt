package com.example

import com.example.audio.BiquadFilter
import com.example.model.EQ_FREQUENCIES_HZ
import com.example.model.EqPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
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
        assertEquals(0f, EqPreset.FLAT.gainsDb.maxOf { kotlin.math.abs(it) }, 0.001f)
    }
}
