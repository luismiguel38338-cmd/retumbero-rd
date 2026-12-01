package com.example.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.model.Album
import com.example.model.Artist
import com.example.model.SortOption
import com.example.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

class MediaStoreRepository(private val context: Context) {

    private val albumArtBaseUri = Uri.parse("content://media/external/audio/albumart")

    suspend fun loadLocalTracks(sortOption: SortOption): List<Track> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<Track>()
        val resolver = context.contentResolver

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.SIZE,
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val sortOrder = when (sortOption) {
            SortOption.TITLE -> "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            SortOption.ARTIST -> "${MediaStore.Audio.Media.ARTIST} COLLATE NOCASE ASC, ${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            SortOption.ALBUM -> "${MediaStore.Audio.Media.ALBUM} COLLATE NOCASE ASC, ${MediaStore.Audio.Media.TRACK} ASC"
        }

        runCatching {
            resolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val dateCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Sin título"
                    val rawArtist = cursor.getString(artistCol)
                    val artist = if (rawArtist.isNullOrBlank() || rawArtist == "<unknown>") {
                        "Artista desconocido"
                    } else {
                        rawArtist
                    }
                    val rawAlbum = cursor.getString(albumCol)
                    val album = if (rawAlbum.isNullOrBlank() || rawAlbum == "<unknown>") {
                        "Álbum desconocido"
                    } else {
                        rawAlbum
                    }
                    val albumId = cursor.getLong(albumIdCol)
                    val duration = cursor.getLong(durationCol).coerceAtLeast(0L)
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol) else null
                    val mimeType = if (mimeCol >= 0) cursor.getString(mimeCol) else null
                    val dateAdded = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                    val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id,
                    )
                    val artUri = if (albumId > 0L) {
                        ContentUris.withAppendedId(albumArtBaseUri, albumId)
                    } else {
                        null
                    }
                    val format = extractFormatLabel(displayName, mimeType)

                    tracks.add(
                        Track(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            albumId = albumId,
                            durationMs = duration,
                            contentUri = contentUri,
                            albumArtUri = artUri,
                            formatLabel = format,
                            filePath = displayName,
                            dateAdded = dateAdded,
                            sizeBytes = sizeBytes,
                        )
                    )
                }
            }
        }
        tracks
    }

    suspend fun loadTrackFromUri(uri: Uri): Track? = withContext(Dispatchers.IO) {
        runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() }
                ?: queryDisplayName(context.contentResolver, uri)?.substringBeforeLast('.')
                ?: "Audio local"
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() }
                ?: "Archivo del teléfono"
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.takeIf { it.isNotBlank() }
                ?: "USB / Carpeta local"
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE)
            retriever.release()

            Track(
                id = uri.toString().hashCode().toLong(),
                title = title,
                artist = artist,
                album = album,
                albumId = -1L,
                durationMs = duration,
                contentUri = uri,
                albumArtUri = null,
                formatLabel = extractFormatLabel(queryDisplayName(context.contentResolver, uri), mime),
                filePath = queryDisplayName(context.contentResolver, uri),
            )
        }.getOrNull()
    }

    suspend fun extractArtworkBytes(track: Track): ByteArray? = withContext(Dispatchers.IO) {
        // 1. Try embedded artwork via MediaMetadataRetriever
        val embedded = runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, track.contentUri)
            val bytes = retriever.embeddedPicture
            retriever.release()
            bytes
        }.getOrNull()
        if (embedded != null && embedded.isNotEmpty()) {
            return@withContext compressArtworkIfNeeded(embedded)
        }

        // 2. Fallback to MediaStore album art URI
        val artUri = track.albumArtUri ?: return@withContext null
        runCatching {
            context.contentResolver.openInputStream(artUri)?.use { input ->
                val raw = input.readBytes()
                if (raw.isNotEmpty()) compressArtworkIfNeeded(raw) else null
            }
        }.getOrNull()
    }

    suspend fun extractLyrics(track: Track): String? = withContext(Dispatchers.IO) {
        // Check ID3v2 USLT (Unsynchronised Lyrics) frame directly from local file bytes
        runCatching {
            context.contentResolver.openInputStream(track.contentUri)?.use { input ->
                val header = ByteArray(10)
                if (input.read(header) == 10 &&
                    header[0] == 'I'.code.toByte() &&
                    header[1] == 'D'.code.toByte() &&
                    header[2] == '3'.code.toByte()
                ) {
                    val tagSize = ((header[6].toInt() and 0x7F) shl 21) or
                        ((header[7].toInt() and 0x7F) shl 14) or
                        ((header[8].toInt() and 0x7F) shl 7) or
                        (header[9].toInt() and 0x7F)
                    val safeSize = tagSize.coerceAtMost(512 * 1024)
                    val tagData = ByteArray(safeSize)
                    var readTotal = 0
                    while (readTotal < safeSize) {
                        val r = input.read(tagData, readTotal, safeSize - readTotal)
                        if (r <= 0) break
                        readTotal += r
                    }
                    parseUsltFromId3(tagData, readTotal)
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun parseUsltFromId3(data: ByteArray, length: Int): String? {
        var pos = 0
        while (pos + 10 < length) {
            val frameId = String(data, pos, 4, Charsets.ISO_8859_1)
            if (frameId.isBlank() || frameId[0] == '\u0000') break
            val frameSize = ((data[pos + 4].toInt() and 0xFF) shl 24) or
                ((data[pos + 5].toInt() and 0xFF) shl 16) or
                ((data[pos + 6].toInt() and 0xFF) shl 8) or
                (data[pos + 7].toInt() and 0xFF)
            if (frameSize <= 0 || pos + 10 + frameSize > length) break
            if (frameId == "USLT" && frameSize > 5) {
                val payloadStart = pos + 10
                val encoding = data[payloadStart].toInt() and 0xFF
                // Skip encoding (1 byte) + language (3 bytes) + content descriptor until null terminator
                var textStart = payloadStart + 4
                val charset = when (encoding) {
                    1, 2 -> Charsets.UTF_16
                    3 -> Charsets.UTF_8
                    else -> Charsets.ISO_8859_1
                }
                if (encoding == 1 || encoding == 2) {
                    while (textStart + 1 < payloadStart + frameSize) {
                        if (data[textStart] == 0.toByte() && data[textStart + 1] == 0.toByte()) {
                            textStart += 2
                            break
                        }
                        textStart += 2
                    }
                } else {
                    while (textStart < payloadStart + frameSize) {
                        if (data[textStart] == 0.toByte()) {
                            textStart++
                            break
                        }
                        textStart++
                    }
                }
                val textLen = (payloadStart + frameSize) - textStart
                if (textLen > 0) {
                    return String(data, textStart, textLen, charset).trim().takeIf { it.isNotBlank() }
                }
            }
            pos += 10 + frameSize
        }
        return null
    }

    fun groupAlbums(tracks: List<Track>): List<Album> {
        return tracks.groupBy { it.albumId to it.album }
            .map { (key, albumTracks) ->
                Album(
                    id = key.first,
                    title = key.second,
                    artist = albumTracks.firstOrNull()?.artist ?: "Artista desconocido",
                    artUri = albumTracks.firstNotNullOfOrNull { it.albumArtUri },
                    trackCount = albumTracks.size,
                )
            }
            .sortedBy { it.title.lowercase() }
    }

    fun groupArtists(tracks: List<Track>): List<Artist> {
        return tracks.groupBy { it.artist }
            .map { (artistName, artistTracks) ->
                Artist(
                    name = artistName,
                    trackCount = artistTracks.size,
                    albumCount = artistTracks.map { it.album }.distinct().size,
                    sampleArtUri = artistTracks.firstNotNullOfOrNull { it.albumArtUri },
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    private fun extractFormatLabel(displayName: String?, mimeType: String?): String {
        val ext = displayName?.substringAfterLast('.', "")?.uppercase()
        if (!ext.isNullOrBlank() && ext.length in 2..5 && ext != displayName.uppercase()) {
            return ext
        }
        return when {
            mimeType?.contains("flac", ignoreCase = true) == true -> "FLAC"
            mimeType?.contains("mp4", ignoreCase = true) == true ||
                mimeType?.contains("aac", ignoreCase = true) == true -> "M4A"
            mimeType?.contains("wav", ignoreCase = true) == true -> "WAV"
            mimeType?.contains("ogg", ignoreCase = true) == true -> "OGG"
            else -> "MP3"
        }
    }

    private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? {
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun compressArtworkIfNeeded(raw: ByteArray): ByteArray {
        if (raw.size <= 350_000) return raw
        val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return raw
        val maxDim = 512
        val scale = minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height, 1f)
        val targetW = (bmp.width * scale).toInt().coerceAtLeast(1)
        val targetH = (bmp.height * scale).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        if (scaled != bmp) bmp.recycle()
        return out.toByteArray()
    }
}
