package com.example.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

/**
 * Motor de ecualizador gráfico reconstruido desde cero (v1.3.1).
 *
 * Sustituye a la antigua cascada de filtros sueltos que vivía dentro de
 * [RetumberoAudioProcessor]. Problemas de la implementación anterior:
 *
 * 1. Cada toque de un deslizador recomputaba SINCRÓNICAMENTE en el hilo de la
 *    interfaz los ~47 biquads de toda la cadena DSP (bandas, estantes, motor de
 *    bajo, calidez, restaurador) y reaplicaba los efectos nativos de Android.
 *    Con el EQ activo, arrastrar una banda saturaba el hilo principal y los
 *    cambios llegaban tarde o se perdían entre recomposiciones: el usuario
 *    percibía que «el EQ no aplica los cambios».
 * 2. La compensación anti-distorsión era una fórmula débil
 *    (-(máx·0,22 + media·0,68), tope -9 dB): con varias bandas vecinas a +8 dB
 *    los filtros peaking de 1/3 de octava se SUMAN (hasta +12 dB reales en las
 *    frecuencias intermedias) y esa compensación apenas recortaba 2–3 dB, así
 *    que la señal llegaba al limitador final aplastada: sonido feo y distorsionado.
 * 3. Al apagar el EQ, el bucle de audio dejaba de llamar a la rampa de
 *    coeficientes (`stepRamp` solo corría con el maestro activo), así que los
 *    filtros quedaban congelados a mitad de camino y el «bypass» no era limpio.
 *
 * Cómo lo resuelve este motor:
 * - Coeficientes peaking RBJ (Audio EQ Cookbook) por banda, calculados con la
 *   frecuencia de muestreo REAL de salida y Q derivado del ancho de banda:
 *   1/3 de octava → Q ≈ 4,318 para las 31 bandas ISO; 1 octava → Q ≈ 1,414.
 * - [updateGains] es O(n) y solo copia el arreglo destino (sin trigonometría):
 *   puede llamarse en cada evento del deslizador sin bloquear la interfaz.
 *   La recomputación de coeficientes ocurre en el hilo de audio, una vez por
 *   bloque, y solo para las bandas cuya ganancia suavizada cambió > 0,02 dB.
 * - Ganancias interpoladas por bloque con rampa exponencial (~12 ms): cambios
 *   en vivo e inmediatos, sin chasquidos ni ruido de cremallera.
 * - Compensación de headroom automática ANTES de la cascada: recorte parcial
 *   (55 %) del mayor realce local (banda + 45 % de la vecina positiva más
 *   fuerte, porque los peaking vecinos se solapan), suavizado con la misma
 *   rampa. Parcial para que el realce se siga oyendo; trabaja junto al
 *   limitador final existente, que actúa como seguro de picos.
 * - Bypass verdadero: al apagar, la ganancia de mezcla wet/dry baja a 0 con
 *   rampa y, una vez asentada, la señal pasa intacta (ni filtros ni recorte).
 *
 * Cero asignaciones dentro de [processSample]: todos los arreglos se crean al
 * construir el motor.
 */
class EqualizerEngine(
    private val frequenciesHz: DoubleArray,
    private val q: Double,
    maxChannels: Int = 8,
    private val maxGainDb: Double = 12.0,
) {
    private val bandCount = frequenciesHz.size

    // Destino escrito desde el hilo de UI (volatile + copia inmutable por llamada)
    @Volatile private var targetGainsDb = DoubleArray(bandCount)
    @Volatile private var targetEnabled = false
    @Volatile private var smoothTransitions = true

    // Estado exclusivo del hilo de audio
    private val smoothedGainsDb = DoubleArray(bandCount)
    private val appliedGainsDb = DoubleArray(bandCount) { Double.NaN }
    private var mixGain = 0.0            // 0 = bypass total, 1 = EQ aplicado por completo
    private var smoothedPreampDb = 0.0
    private var preampLinear = 1.0
    private var currentSampleRate = 0

    // Coeficientes TDF-II por banda: b0, b1, b2, a1, a2 (a0 normalizado a 1)
    private val coeffs = Array(bandCount) { doubleArrayOf(1.0, 0.0, 0.0, 0.0, 0.0) }
    private val z1 = Array(bandCount) { DoubleArray(maxChannels) }
    private val z2 = Array(bandCount) { DoubleArray(maxChannels) }

    /**
     * Publica nuevas ganancias destino. Barato a propósito: NUNCA calcula
     * coeficientes; eso ocurre en el hilo de audio dentro de [prepareBlock].
     */
    fun updateGains(gainsDb: DoubleArray, enabled: Boolean) {
        val copy = DoubleArray(bandCount)
        for (i in 0 until bandCount) {
            copy[i] = gainsDb.getOrElse(i) { 0.0 }.coerceIn(-maxGainDb, maxGainDb)
        }
        targetGainsDb = copy
        targetEnabled = enabled
    }

    fun setSmoothTransitions(smooth: Boolean) {
        smoothTransitions = smooth
    }

    fun reset() {
        for (b in 0 until bandCount) {
            z1[b].fill(0.0)
            z2[b].fill(0.0)
            appliedGainsDb[b] = Double.NaN
        }
    }

    /**
     * Avanza las rampas y recomputa solo los coeficientes que cambiaron.
     * Debe llamarse una vez por bloque antes de procesar sus muestras.
     */
    fun prepareBlock(sampleRate: Int, frameCount: Int) {
        if (sampleRate <= 0 || frameCount <= 0) return
        val rateChanged = sampleRate != currentSampleRate
        if (rateChanged) {
            currentSampleRate = sampleRate
            for (b in 0 until bandCount) appliedGainsDb[b] = Double.NaN
        }

        val frames = frameCount.coerceAtLeast(1)
        val gainTauSec = if (smoothTransitions) 0.012 else 0.002
        val gainAlpha = 1.0 - exp(-frames / (gainTauSec * sampleRate))
        val mixTauSec = if (smoothTransitions) 0.015 else 0.003
        val mixAlpha = 1.0 - exp(-frames / (mixTauSec * sampleRate))

        val targets = targetGainsDb
        for (b in 0 until bandCount) {
            smoothedGainsDb[b] += (targets[b] - smoothedGainsDb[b]) * gainAlpha
        }

        val targetMix = if (targetEnabled) 1.0 else 0.0
        mixGain += (targetMix - mixGain) * mixAlpha
        if (abs(mixGain - targetMix) < 0.0005) mixGain = targetMix

        // Headroom: solo compensa cuando el EQ está activo; en bypass vuelve a 0 dB.
        val targetPreampDb = if (targetEnabled) -computeHeadroomDb(targets) else 0.0
        smoothedPreampDb += (targetPreampDb - smoothedPreampDb) * gainAlpha
        if (abs(smoothedPreampDb) < 0.001) smoothedPreampDb = 0.0
        preampLinear = 10.0.pow(smoothedPreampDb / 20.0)

        for (b in 0 until bandCount) {
            val applied = appliedGainsDb[b]
            if (applied.isNaN() || abs(smoothedGainsDb[b] - applied) > 0.02) {
                computePeakingCoefficients(b, smoothedGainsDb[b])
                appliedGainsDb[b] = smoothedGainsDb[b]
            }
        }
    }

    /**
     * Peor realce local estimado: cada banda más el 45 % de su vecina positiva
     * más fuerte (los filtros de 1/3 de octava se solapan y se suman entre sí).
     *
     * La compensación es PARCIAL (55 % del peor realce): recortar el 100 %
     * anulaba el realce de una sola banda (un tono en esa frecuencia salía
     * igual que sin EQ) y el ecualizador «no se oía». Con el 55 % el realce
     * se sigue oyendo claro y el limitador final absorbe los picos que queden,
     * sin el aplastamiento del motor viejo (que apenas recortaba 2-3 dB).
     */
    private fun computeHeadroomDb(gains: DoubleArray): Double {
        var worst = 0.0
        for (i in gains.indices) {
            val g = gains[i]
            if (g <= 0.0) continue
            var neighbor = 0.0
            if (i > 0) neighbor = max(neighbor, gains[i - 1])
            if (i < gains.lastIndex) neighbor = max(neighbor, gains[i + 1])
            val local = g + 0.45 * max(neighbor, 0.0)
            if (local > worst) worst = local
        }
        return (worst * 0.55).coerceIn(0.0, 14.0)
    }

    /** Peaking RBJ con la frecuencia de muestreo real; ganancia ~0 = identidad. */
    private fun computePeakingCoefficients(band: Int, gainDb: Double) {
        val c = coeffs[band]
        val freq = frequenciesHz[band]
        if (abs(gainDb) < 0.02 || currentSampleRate <= 0 || freq >= currentSampleRate * 0.48) {
            c[0] = 1.0; c[1] = 0.0; c[2] = 0.0; c[3] = 0.0; c[4] = 0.0
            return
        }
        val a = 10.0.pow(gainDb / 40.0)
        val omega = 2.0 * PI * freq / currentSampleRate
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
        c[0] = rawB0 * invA0
        c[1] = rawB1 * invA0
        c[2] = rawB2 * invA0
        c[3] = rawA1 * invA0
        c[4] = rawA2 * invA0
    }

    /**
     * Procesa una muestra. Con el EQ apagado y la rampa asentada devuelve la
     * entrada intacta (bypass verdadero, sin recorte de headroom).
     */
    fun processSample(channel: Int, input: Double): Double {
        if (mixGain <= 0.0005 && smoothedPreampDb == 0.0) return input
        // Defensa (v1.3.2): el llamante ya limita los canales a 8 en
        // onConfigure, pero un índice fuera de rango aquí tumbaría el hilo de
        // audio; se acota al último canal con estado en vez de lanzar.
        val ch = channel.coerceIn(0, z1[0].lastIndex)
        val dry = input * preampLinear
        var wet = dry
        for (b in 0 until bandCount) {
            val c = coeffs[b]
            if (c[0] == 1.0 && c[1] == 0.0 && c[2] == 0.0 && c[3] == 0.0 && c[4] == 0.0) continue
            val out = c[0] * wet + z1[b][ch]
            z1[b][ch] = c[1] * wet - c[3] * out + z2[b][ch]
            z2[b][ch] = c[2] * wet - c[4] * out
            wet = out
        }
        return if (mixGain >= 0.9995) wet else dry + (wet - dry) * mixGain
    }
}
