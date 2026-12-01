package com.example.model

import kotlinx.serialization.Serializable

val EQ_FREQUENCIES_HZ = intArrayOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)
val EQ_BAND_LABELS = listOf("31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K")

const val EQ_MIN_DB = -12f
const val EQ_MAX_DB = 12f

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
    val balance: Float = 0f, // -1f (Left) .. 0f (Center) .. 1f (Right)
    val subwooferMode: Boolean = false,
    val subwooferLevelPercent: Int = 80,
)

@Serializable
enum class SortOption(val label: String) {
    TITLE("Título"),
    ARTIST("Artista"),
    ALBUM("Álbum"),
}

enum class SleepTimerOption(val label: String, val minutes: Int) {
    OFF("Nunca", 0),
    MIN_15("15 minutos", 15),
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
data class AppSettings(
    val speakerProtection: Boolean = true,
    val dangerousLevelWarning: Boolean = true,
    val smoothEqTransitions: Boolean = true,
    val safeVolumeLimitPercent: Int = 90,
    val gaplessPlayback: Boolean = true,
    val crossfadeSeconds: Int = 6,
    val sleepTimerMinutes: Int = 0,
    val keepScreenOn: Boolean = false,
    val showLyrics: Boolean = true,
    val highAudioQuality: Boolean = true,
    val sortOption: SortOption = SortOption.TITLE,
    val playbackNotifications: Boolean = true,
    val evenVolumeEnabled: Boolean = false,
    val shakeToChangeEnabled: Boolean = false,
    val shakeSensitivity: Float = 0.65f,
    val floatingPlayerEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val playbackPitchSemitones: Int = 0,
)
