package com.example.model

import android.net.Uri
import kotlinx.serialization.Serializable

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: Uri,
    val albumArtUri: Uri?,
    val formatLabel: String = "MP3",
    val filePath: String? = null,
    val dateAdded: Long = 0L,
    val sizeBytes: Long = 0L,
    val genre: String = "",
    val year: String = "",
    val folderName: String = "Música",
    val folderPath: String = "Music",
)

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val artUri: Uri?,
    val trackCount: Int,
)

data class Artist(
    val name: String,
    val trackCount: Int,
    val albumCount: Int,
    val sampleArtUri: Uri?,
)

@Serializable
data class UserPlaylist(
    val id: String,
    val name: String,
    val trackIds: List<Long> = emptyList(),
)

enum class StereoSourceMode(val displayLabel: String) {
    PHONE_MP3("TELÉFONO — MP3"),
    PHONE_ALL("TELÉFONO — AUDIO"),
    FAVORITES_MIX("TELÉFONO — FAV"),
}
