package com.example.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Double-precision Transposed Direct Form II Biquad filter (RBJ Audio EQ Cookbook).
 * Numerically stable even at 31 Hz sub-bass frequencies.
 */
class BiquadFilter(private val maxChannels: Int = 8) {

    @Volatile private var b0 = 1.0
    @Volatile private var b1 = 0.0
    @Volatile private var b2 = 0.0
    @Volatile private var a1 = 0.0
    @Volatile private var a2 = 0.0
    @Volatile private var isBypass = true

    private val z1 = DoubleArray(maxChannels)
    private val z2 = DoubleArray(maxChannels)

    fun reset() {
        z1.fill(0.0)
        z2.fill(0.0)
    }

    fun configurePeaking(sampleRate: Int, centerFreqHz: Double, q: Double, gainDb: Double) {
        if (kotlin.math.abs(gainDb) < 0.05 || sampleRate <= 0 || centerFreqHz >= sampleRate * 0.48) {
            isBypass = true
            b0 = 1.0
            b1 = 0.0
            b2 = 0.0
            a1 = 0.0
            a2 = 0.0
            return
        }

        val a = 10.0.pow(gainDb / 40.0)
        val omega = 2.0 * PI * centerFreqHz / sampleRate
        val sinW = sin(omega)
        val cosW = cos(omega)
        val alpha = sinW / (2.0 * q)

        val rawB0 = 1.0 + alpha * a
        val rawB1 = -2.0 * cosW
        val rawB2 = 1.0 - alpha * a
        val rawA0 = 1.0 + alpha / a
        val rawA1 = -2.0 * cosW
        val rawA2 = 1.0 - alpha / a

        val invA0 = 1.0 / rawA0
        b0 = rawB0 * invA0
        b1 = rawB1 * invA0
        b2 = rawB2 * invA0
        a1 = rawA1 * invA0
        a2 = rawA2 * invA0
        isBypass = false
    }

    fun configureLowShelf(sampleRate: Int, shelfFreqHz: Double, slope: Double, gainDb: Double) {
        if (kotlin.math.abs(gainDb) < 0.05 || sampleRate <= 0) {
            isBypass = true
            b0 = 1.0
            b1 = 0.0
            b2 = 0.0
            a1 = 0.0
            a2 = 0.0
            return
        }

        val a = 10.0.pow(gainDb / 40.0)
        val omega = 2.0 * PI * shelfFreqHz / sampleRate
        val sinW = sin(omega)
        val cosW = cos(omega)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * (sinW / 2.0) * sqrt((a + 1.0 / a) * (1.0 / slope - 1.0) + 2.0)

        val rawB0 = a * ((a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha)
        val rawB1 = 2.0 * a * ((a - 1.0) - (a + 1.0) * cosW)
        val rawB2 = a * ((a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha)
        val rawA0 = (a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha
        val rawA1 = -2.0 * ((a - 1.0) + (a + 1.0) * cosW)
        val rawA2 = (a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha

        val invA0 = 1.0 / rawA0
        b0 = rawB0 * invA0
        b1 = rawB1 * invA0
        b2 = rawB2 * invA0
        a1 = rawA1 * invA0
        a2 = rawA2 * invA0
        isBypass = false
    }

    fun processSample(channel: Int, input: Double): Double {
        if (isBypass || channel >= maxChannels) return input
        val out = b0 * input + z1[channel]
        z1[channel] = b1 * input - a1 * out + z2[channel]
        z2[channel] = b2 * input - a2 * out
        return out
    }
}
