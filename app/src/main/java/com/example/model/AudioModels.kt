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
