package com.example.model

import kotlinx.serialization.Serializable
import kotlin.math.ln
import kotlin.math.roundToInt

// 10 bandas clásicas (Hz)
val EQ_FREQUENCIES_HZ = intArrayOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)
val EQ_BAND_LABELS = listOf("31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K")

// 31 bandas ISO de 1/3 de octava para el Ecualizador PRO
val EQ_PRO_FREQUENCIES_HZ = intArrayOf(
    20, 25, 31, 40, 50, 63, 80, 100, 125, 160,
    200, 250, 315, 400, 500, 630, 800, 1000, 1250, 1600,
    2000, 2500, 3150, 4000, 5000, 6300, 8000, 10000, 12500, 14000, 16000,
)
val EQ_PRO_BAND_LABELS = listOf(
    "20", "25", "31", "40", "50", "63", "80", "100", "125", "160",
    "200", "250", "315", "400", "500", "630", "800", "1K", "1.2K", "1.6K",
    "2K", "2.5K", "3.1K", "4K", "5K", "6.3K", "8K", "10K", "12.5K", "14K", "16K",
)

const val EQ_MIN_DB = -12f
const val EQ_MAX_DB = 12f

/**
 * Interpola suavemente 10 ganancias de banda a 31 bandas ISO (y viceversa) en escala logarítmica.
 */
fun interpolate10To31(gains10: List<Float>): List<Float> {
    if (gains10.isEmpty()) return List(EQ_PRO_FREQUENCIES_HZ.size) { 0f }
    val safe10 = List(10) { idx -> gains10.getOrElse(idx) { 0f } }
    val log10Freqs = EQ_FREQUENCIES_HZ.map { ln(it.toDouble()) }
    return EQ_PRO_FREQUENCIES_HZ.map { fHz ->
        val lf = ln(fHz.toDouble())
        when {
            lf <= log10Freqs.first() -> safe10.first()
            lf >= log10Freqs.last() -> safe10.last()
            else -> {
                var idx = 0
                while (idx < log10Freqs.lastIndex - 1 && lf > log10Freqs[idx + 1]) {
                    idx++
                }
                val f0 = log10Freqs[idx]
                val f1 = log10Freqs[idx + 1]
                val t = ((lf - f0) / (f1 - f0).coerceAtLeast(1e-6)).toFloat().coerceIn(0f, 1f)
                (safe10[idx] + (safe10[idx + 1] - safe10[idx]) * t).coerceIn(EQ_MIN_DB, EQ_MAX_DB)
            }
        }
    }
}

fun downsample31To10(gains31: List<Float>): List<Float> {
    if (gains31.size != EQ_PRO_FREQUENCIES_HZ.size) {
        return List(10) { gains31.getOrElse(it) { 0f } }
    }
    // Índices en 31 bandas correspondientes a 31, 63, 125, 250, 500, 1K, 2K, 4K, 8K, 16K
    val mapIdx = intArrayOf(2, 5, 8, 11, 14, 17, 20, 23, 26, 30)
    return mapIdx.map { idx -> gains31[idx].coerceIn(EQ_MIN_DB, EQ_MAX_DB) }
}

@Serializable
enum class EqPreset(
    val label: String,
    val gainsDb: List<Float>,
) {
    CUSTOM("Personalizado", listOf(6f, 4f, 2f, 0f, -1f, -3f, 1f, 3f, 2f, 2f)),
    HEAVY_BASS("Bajos Potentes", listOf(10f, 8.5f, 6f, 2.5f, 0f, -1f, 1f, 2.5f, 3f, 2.5f)),
    BACHATA("Bachata", listOf(4f, 5f, 3.5f, 1f, 1.5f, 3f, 5f, 5.5f, 4.5f, 3.5f)),
    MERENGUE("Merengue", listOf(5f, 6f, 4f, 1f, 2f, 4f, 6f, 5f, 4f, 3f)),
    URBANO("Urbano", listOf(9f, 8f, 5f, 1.5f, -1f, 1f, 2.5f, 4f, 4.5f, 3.5f)),
    BALADA("Balada", listOf(2.5f, 3f, 2f, 1.5f, 3f, 4f, 3.5f, 2.5f, 2f, 1.5f)),
    FLAT("Plano", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
}

@Serializable
enum class ReverbType(val label: String, val androidPreset: Short) {
    SALA("Sala", 2.toShort()),   // PresetReverb.PRESET_MEDIUMROOM
    PLACA("Placa", 5.toShort()), // PresetReverb.PRESET_PLATE
    HALL("Hall", 4.toShort()),   // PresetReverb.PRESET_LARGEHALL
}

@Serializable
data class EqualizerState(
    val enabled: Boolean = true,
    val preset: EqPreset = EqPreset.CUSTOM,
    val bandGainsDb: List<Float> = EqPreset.CUSTOM.gainsDb,
    val isProMode: Boolean = false,
    val proBandGainsDb: List<Float> = interpolate10To31(EqPreset.CUSTOM.gainsDb),
    val bassBoostPercent: Int = 70,
    val virtualizerPercent: Int = 40,
)

@Serializable
data class SoundEffectsState(
    val retumbeMode: Boolean = false,
    val bassBoostEnabled: Boolean = true,
    val bassBoostPercent: Int = 70,
    val surroundEnabled: Boolean = true,
    val surroundPercent: Int = 45,
    val reverbEnabled: Boolean = true,
    val reverbPercent: Int = 20,
    val reverbType: ReverbType = ReverbType.SALA,
    val volumeAmpEnabled: Boolean = true,
    val volumeAmpPercent: Int = 60,
    val nightCompressorEnabled: Boolean = false,
    val balance: Float = 0f, // -1f (Izquierda) .. 0f (Centro) .. 1f (Derecha)
    val subwooferMode: Boolean = false,
    val subwooferLevelPercent: Int = 80,
    val vocalRemoverEnabled: Boolean = false,
    val vocalRemoverPercent: Int = 80, // 0..100% cancelación de canal central
)

@Serializable
enum class SortOption(val label: String) {
    TITLE("Por nombre (A–Z)"),
    ARTIST("Por artista"),
    ALBUM("Por álbum"),
    DATE_NEWEST("Por fecha (más nuevas primero)"),
    DURATION("Por duración"),
    SIZE_DESC("Por tamaño del archivo"),
}

enum class SleepTimerOption(val label: String, val minutes: Int) {
    OFF("Nunca", 0),
    MIN_10("10 minutos", 10),
    MIN_20("20 minutos", 20),
    MIN_30("30 minutos", 30),
    MIN_45("45 minutos", 45),
    MIN_60("60 minutos", 60),
}

enum class RepeatModeState {
    OFF,
    ALL,
    ONE,
}

@Serializable
enum class TouchlessSensitivity(val label: String) {
    LOW("Baja"),
    MEDIUM("Media"),
    HIGH("Alta"),
}

@Serializable
data class AppSettings(
    val speakerProtection: Boolean = true,
    val dangerousLevelWarning: Boolean = true,
    val smoothEqTransitions: Boolean = true,
    val safeVolumeLimitPercent: Int = 90,
    val gaplessPlayback: Boolean = true,
    val crossfadeSeconds: Int = 6,
    val sleepTimerMinutes: Int = 0,
    val sleepEndOfTrack: Boolean = false,
    val sleepFadeOutVolume: Boolean = true,
    val keepScreenOn: Boolean = false,
    val showLyrics: Boolean = true,
    val highAudioQuality: Boolean = true,
    val sortOption: SortOption = SortOption.TITLE,
    val genreFilter: String = "Todas",
    val playbackNotifications: Boolean = true,
    val evenVolumeEnabled: Boolean = false,
    val shakeToChangeEnabled: Boolean = false,
    val shakeSensitivity: Float = 0.65f,
    val floatingPlayerEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val playbackPitchSemitones: Int = 0,
    // Nuevas preferencias de Prompt 7
    val perSongEqEnabled: Boolean = true,
    val autoGenreEqEnabled: Boolean = false,
    val touchlessNextEnabled: Boolean = false,
    val touchlessPrevEnabled: Boolean = false,
    val touchlessSensitivity: TouchlessSensitivity = TouchlessSensitivity.MEDIUM,
    val pauseOnWiredUnplug: Boolean = true,
    val pauseOnBluetoothDisconnect: Boolean = true,
    val resumeOnReconnect: Boolean = false,
    val autoScanNewSongs: Boolean = true,
    val rememberVolumePerOutput: Boolean = true,
    val headsetMultiTapEnabled: Boolean = true,
    val pocketModeEnabled: Boolean = false,
)

/** Calcula 5 macros del Mini Ecualizador a partir de 10 bandas. */
fun computeMiniEqBandsFrom10(gains10: List<Float>): List<Float> {
    val g = List(10) { gains10.getOrElse(it) { 0f } }
    return listOf(
        ((g[0] + g[1]) / 2f).roundToInt().toFloat(),
        ((g[2] + g[3]) / 2f).roundToInt().toFloat(),
        ((g[4] + g[5]) / 2f).roundToInt().toFloat(),
        ((g[6] + g[7]) / 2f).roundToInt().toFloat(),
        ((g[8] + g[9]) / 2f).roundToInt().toFloat(),
    )
}

// --- Procesador en Vivo (Pantalla 55 — «Epic Bass») ---

val EQ_LIVE_KNOB_FREQUENCIES_HZ = intArrayOf(80, 250, 1000, 3500, 10000)
val EQ_LIVE_KNOB_LABELS = listOf("80 Hz", "250 Hz", "1 kHz", "3,5 kHz", "10 kHz")

@Serializable
data class LiveProcessorState(
    val active: Boolean = true,
    val tubeStripEnabled: Boolean = true,
    val tubeDrivePercent: Int = 30,
    val warmthPercent: Int = 35,
    val sweepHz: Float = 62f,
    val widePercent: Int = 55,
    val restorerLevelPercent: Int = 45,
)

data class LiveProcessorTelemetry(
    val fftSpectrum30To150Hz: List<Float> = List(32) { 0f },
    val bassEnergyFraction: Float = 0f,
    val bassEnergyDb: Float = -60f,
    val peakFraction: Float = 0f,
    val peakDb: Float = -60f,
    val limiterGrDb: Float = 0f,
)

/** Lee las 5 perillas del Procesador en Vivo interpoladas desde las 10 bandas reales del EQ. */
fun extract5KnobsFrom10Bands(gains10: List<Float>): List<Float> {
    val safe10 = List(10) { idx -> gains10.getOrElse(idx) { 0f } }
    val log10Freqs = EQ_FREQUENCIES_HZ.map { ln(it.toDouble()) }
    return EQ_LIVE_KNOB_FREQUENCIES_HZ.map { knobHz ->
        val lk = ln(knobHz.toDouble())
        var idx = 0
        while (idx < log10Freqs.lastIndex - 1 && lk > log10Freqs[idx + 1]) {
            idx++
        }
        val f0 = log10Freqs[idx]
        val f1 = log10Freqs[idx + 1]
        val t = ((lk - f0) / (f1 - f0).coerceAtLeast(1e-6)).toFloat().coerceIn(0f, 1f)
        (safe10[idx] + (safe10[idx + 1] - safe10[idx]) * t).coerceIn(EQ_MIN_DB, EQ_MAX_DB)
    }
}

/**
 * Aplica el movimiento de una de las 5 perillas (80 Hz, 250 Hz, 1 kHz, 3,5 kHz, 10 kHz)
 * directamente sobre la cadena real de 10 bandas usando interpolación suave entre perillas vecinas.
 */
fun applySingleLiveKnobTo10Bands(
    current10: List<Float>,
    knobIndex: Int,
    targetGainDb: Float,
): List<Float> {
    if (knobIndex !in EQ_LIVE_KNOB_FREQUENCIES_HZ.indices) return current10
    val clampedTarget = targetGainDb.coerceIn(EQ_MIN_DB, EQ_MAX_DB)
    val knobs5 = extract5KnobsFrom10Bands(current10).toMutableList()
    knobs5[knobIndex] = clampedTarget

    val logKnobs = EQ_LIVE_KNOB_FREQUENCIES_HZ.map { ln(it.toDouble()) }
    return EQ_FREQUENCIES_HZ.mapIndexed { idx10, freqHz ->
        val lf = ln(freqHz.toDouble())
        val baseVal = when {
            lf <= logKnobs.first() -> knobs5.first()
            lf >= logKnobs.last() -> knobs5.last()
            else -> {
                var kIdx = 0
                while (kIdx < logKnobs.lastIndex - 1 && lf > logKnobs[kIdx + 1]) {
                    kIdx++
                }
                val f0 = logKnobs[kIdx]
                val f1 = logKnobs[kIdx + 1]
                val t = ((lf - f0) / (f1 - f0).coerceAtLeast(1e-6)).toFloat().coerceIn(0f, 1f)
                knobs5[kIdx] + (knobs5[kIdx + 1] - knobs5[kIdx]) * t
            }
        }
        // Conserva suavemente la forma previa donde no influye directamente esta perilla
        val dist = kotlin.math.abs(lf - logKnobs[knobIndex])
        val influence = if (dist < 1.35) (1.0 - dist / 1.35).toFloat() else 0f
        val prev = current10.getOrElse(idx10) { 0f }
        (prev + (baseVal - prev) * influence.coerceAtLeast(0.55f)).coerceIn(EQ_MIN_DB, EQ_MAX_DB)
    }
}

