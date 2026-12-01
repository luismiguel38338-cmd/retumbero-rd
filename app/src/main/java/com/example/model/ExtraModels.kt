package com.example.model

import android.net.Uri
import kotlinx.serialization.Serializable

@Serializable
data class TrackMetadataOverride(
    val trackId: Long,
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val genre: String? = null,
    val year: String? = null,
    val customArtPath: String? = null,
)

data class DuplicateGroup(
    val groupKey: String,
    val displayTitle: String,
    val displayArtist: String,
    val tracks: List<Track>,
)

data class MusicFolder(
    val path: String,
    val name: String,
    val trackCount: Int,
    val isHidden: Boolean = false,
)

data class LocalVideo(
    val id: Long,
    val title: String,
    val durationMs: Long,
    val contentUri: Uri,
    val sizeBytes: Long,
    val dateAdded: Long,
    val folderName: String,
)

@Serializable
data class PlaybackHistoryItem(
    val trackId: Long,
    val title: String,
    val artist: String,
    val albumArtUri: String? = null,
    val playedAtMs: Long,
)

@Serializable
data class ResumeProgressItem(
    val trackId: Long,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMs: Long,
)

@Serializable
data class MusicAlarmConfig(
    val enabled: Boolean = false,
    val hour: Int = 6,
    val minute: Int = 30,
    val daysEnabled: List<Boolean> = listOf(true, true, true, true, true, false, false),
    val trackId: Long? = null,
    val fadeInVolume: Boolean = true,
)

@Serializable
data class VoiceRecordingItem(
    val id: String,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val createdAtMs: Long,
)

data class AudioOutputDevice(
    val id: Int,
    val name: String,
    val subtitle: String,
    val isBluetooth: Boolean,
    val isActive: Boolean,
)

data class TvCastDevice(
    val id: String,
    val name: String,
    val subtitle: String,
    val isConnected: Boolean,
    val isWifiRemote: Boolean,
)

enum class ConvertFormat(
    val label: String,
    val mimeType: String,
    val extension: String,
) {
    MP3("MP3", "audio/mpeg", "mp3"),
    AAC("AAC", "audio/mp4a-latm", "m4a"),
    OGG("OGG", "audio/ogg", "ogg"),
    WAV("WAV", "audio/wav", "wav"),
}

data class AutoCoverResultItem(
    val trackId: Long,
    val title: String,
    val artist: String,
    val coverUri: Uri,
)

@Serializable
data class RetumberoBackupBundle(
    val version: Int = 1,
    val createdAtMs: Long,
    val equalizer: EqualizerState,
    val effects: SoundEffectsState,
    val settings: AppSettings,
    val playlists: List<UserPlaylist>,
    val favoriteIds: Set<Long>,
    val hiddenFolders: Set<String>,
    val metadataOverrides: List<TrackMetadataOverride>,
    val alarmConfig: MusicAlarmConfig,
)
