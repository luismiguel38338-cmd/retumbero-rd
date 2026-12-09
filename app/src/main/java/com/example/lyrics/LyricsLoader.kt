package com.example.lyrics

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import com.example.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Carga la letra sincronizada de una pista usando SOLO fuentes locales y sin
 * conexión: primero el archivo `.lrc` que vive junto a la canción (misma
 * carpeta y mismo nombre) y, si no hay, el texto incrustado en el audio
 * (USLT) por si viniera en formato LRC. Todo va envuelto en `runCatching`:
 * un archivo dañado o ilegible jamás tumba la reproducción, simplemente se
 * trata como «sin letra».
 */
object LyricsLoader {

    /** Tope de tamaño del .lrc: una letra real pesa unos pocos KB. */
    private const val MAX_LRC_BYTES = 1_500_000

    /** Tope de líneas útiles para la vista animada. */
    private const val MAX_LINES = 600

    private val LINE_TIME = Regex("""\[(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?\]""")
    private val WORD_TIME = Regex("""<(\d{1,3}):(\d{1,2})(?:[.:](\d{1,3}))?>""")
    private val OFFSET_TAG = Regex("""\[offset:\s*([+-]?\d+)\s*]""", RegexOption.IGNORE_CASE)

    suspend fun load(context: Context, track: Track, embeddedText: String?): LyricsContent =
        withContext(Dispatchers.IO) {
            runCatching { resolve(context, track, embeddedText) }
                .getOrElse { LyricsContent.None }
        }

    private fun resolve(context: Context, track: Track, embeddedText: String?): LyricsContent {
        val sidecar = readSidecar(context, track)
        if (sidecar != null) {
            val parsed = parseLrc(sidecar, track.durationMs)
            if (parsed.isNotEmpty()) return LyricsContent.Synced(parsed, fromSidecar = true)
            if (sidecar.isNotBlank()) return LyricsContent.Plain(sidecar.trim())
        }
        val embedded = embeddedText?.takeIf { it.isNotBlank() }
        if (embedded != null) {
            val parsed = parseLrc(embedded, track.durationMs)
            if (parsed.isNotEmpty()) return LyricsContent.Synced(parsed, fromSidecar = false)
            return LyricsContent.Plain(embedded.trim())
        }
        return LyricsContent.None
    }

    // ------------------------------------------------------------------
    // Archivo .lrc vecino
    // ------------------------------------------------------------------

    private fun readSidecar(context: Context, track: Track): String? {
        val path = track.filePath?.takeIf { it.isNotBlank() } ?: return null

        // 1) Lectura directa: misma carpeta, mismo nombre base, extensión .lrc
        val dot = path.lastIndexOf('.')
        val base = if (dot > path.lastIndexOf('/')) path.substring(0, dot) else path
        for (ext in listOf(".lrc", ".LRC")) {
            val text = runCatching {
                val file = File(base + ext)
                if (file.isFile && file.length() in 1..MAX_LRC_BYTES) {
                    file.readText(Charsets.UTF_8)
                } else {
                    null
                }
            }.getOrNull()
            if (text != null) return text
        }

        // 2) Respaldo en Android 10+: buscar el .lrc indexado por MediaStore.Files
        //    (nombre + carpeta relativa), por si el acceso directo está bloqueado.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val text = runCatching { readSidecarViaMediaStore(context, path) }.getOrNull()
            if (text != null) return text
        }
        return null
    }

    private fun readSidecarViaMediaStore(context: Context, audioPath: String): String? {
        val segments = audioPath.split('/').filter { it.isNotEmpty() }
        if (segments.size < 4) return null
        val fileName = segments.last()
        val baseName = fileName.substringBeforeLast('.', fileName)
        // La ruta relativa salta el volumen (/storage/<volumen>/…) y la propia canción.
        val relativePath = segments.drop(2).dropLast(1).joinToString("/") + "/"

        val collection = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(MediaStore.Files.FileColumns._ID)
        val selection = "${MediaStore.Files.FileColumns.DISPLAY_NAME} = ? AND " +
            "${MediaStore.Files.FileColumns.RELATIVE_PATH} = ?"
        val selectionArgs = arrayOf("$baseName.lrc", relativePath)
        context.contentResolver.query(collection, projection, selection, selectionArgs, null)
            ?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val id = cursor.getLong(0)
                val itemUri = ContentUris.withAppendedId(collection, id)
                return context.contentResolver.openInputStream(itemUri)?.use { input ->
                    // Lectura acotada: nunca se carga en memoria más del tope.
                    val buffer = ByteArrayOutputStream()
                    val chunk = ByteArray(8192)
                    var total = 0
                    var overflow = false
                    while (true) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_LRC_BYTES) {
                            overflow = true
                            break
                        }
                        buffer.write(chunk, 0, read)
                    }
                    if (overflow || total == 0) null else String(buffer.toByteArray(), Charsets.UTF_8)
                }
            }
        return null
    }

    // ------------------------------------------------------------------
    // Parser LRC
    // ------------------------------------------------------------------

    /**
     * Parsea texto LRC: líneas `[mm:ss.xx]`, varias marcas por línea y
     * etiquetas de palabra `<mm:ss.xx>` cuando vienen. La etiqueta global
     * `[offset:±ms]` se suma a todas las marcas (convención habitual).
     * Entrada malformada → lista vacía o parcial, nunca excepción.
     */
    internal fun parseLrc(raw: String, durationMs: Long): List<LyricLine> {
        if (raw.isBlank()) return emptyList()
        val offsetMs = OFFSET_TAG.find(raw)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L

        val collected = ArrayList<LyricLine>()
        for (rawLine in raw.lineSequence()) {
            if (collected.size >= MAX_LINES) break
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            val stamps = LINE_TIME.findAll(line).toList()
            if (stamps.isEmpty()) continue

            val textPart = line.substring(stamps.last().range.last + 1)
            val (cleanText, taggedWords) = extractWords(textPart)
            if (cleanText.isBlank()) continue

            for (stamp in stamps) {
                val stampTime = stampMs(stamp)
                val startMs = (stampTime + offsetMs).coerceAtLeast(0L)
                val words = taggedWords.map { word ->
                    // Centinela -1: palabra sin etiqueta propia → canta con la línea.
                    val base = if (word.startMs < 0L) stampTime else word.startMs
                    word.copy(startMs = (base + offsetMs).coerceAtLeast(0L))
                }
                collected += LyricLine(startMs = startMs, text = cleanText, words = words)
            }
        }

        val sorted = collected
            .sortedBy { it.startMs }
            .distinctBy { it.startMs to it.text }
            .take(MAX_LINES)
        if (sorted.isEmpty()) return emptyList()

        // Líneas sin etiquetas de palabra: repartir su duración entre las palabras.
        return sorted.mapIndexed { index, line ->
            if (line.words.isNotEmpty() || line.text.isBlank()) {
                line
            } else {
                val endMs = when {
                    index + 1 < sorted.size -> sorted[index + 1].startMs
                    durationMs > line.startMs -> durationMs
                    else -> line.startMs + 5_000L
                }
                line.copy(words = distributeWords(line.text, line.startMs, endMs))
            }
        }
    }

    /**
     * Extrae el texto limpio y las palabras con tiempo propio de una línea.
     * Sin etiquetas `<...>` devuelve el texto tal cual y lista vacía.
     */
    private fun extractWords(textPart: String): Pair<String, List<LyricWord>> {
        val matches = WORD_TIME.findAll(textPart).toList()
        if (matches.isEmpty()) {
            // Quita restos de etiquetas sueltas que no sean tiempos de línea.
            val clean = textPart.replace(WORD_TIME, "").trim().replace(Regex("""\s+"""), " ")
            return clean to emptyList()
        }
        val words = ArrayList<LyricWord>()
        val clean = StringBuilder()
        // Texto anterior a la primera etiqueta: se canta desde el inicio de la línea;
        // su tiempo real lo pone el llamador con la marca de la línea (queda >= inicio).
        val headEnd = matches.first().range.first
        if (headEnd > 0) {
            val head = textPart.substring(0, headEnd).trim()
            if (head.isNotEmpty()) {
                head.split(Regex("""\s+""")).filter { it.isNotEmpty() }.forEach { piece ->
                    // -1 = sin etiqueta propia; el llamador le pone la marca de la línea.
                    words += LyricWord(piece, -1L)
                    if (clean.isNotEmpty()) clean.append(' ')
                    clean.append(piece)
                }
            }
        }
        matches.forEachIndexed { index, match ->
            val segStart = match.range.last + 1
            val segEnd = if (index + 1 < matches.size) matches[index + 1].range.first else textPart.length
            if (segStart >= segEnd) return@forEachIndexed
            val segment = textPart.substring(segStart, segEnd).trim()
            if (segment.isEmpty()) return@forEachIndexed
            val wordStart = stampMs(match)
            segment.split(Regex("""\s+""")).filter { it.isNotEmpty() }.forEach { piece ->
                words += LyricWord(piece, wordStart)
                if (clean.isNotEmpty()) clean.append(' ')
                clean.append(piece)
            }
        }
        return clean.toString() to words
    }

    private fun distributeWords(text: String, startMs: Long, endMs: Long): List<LyricWord> {
        val parts = text.split(Regex("""\s+""")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return emptyList()
        val span = (endMs - startMs).coerceAtLeast(parts.size.toLong())
        val step = span / parts.size
        return parts.mapIndexed { index, word -> LyricWord(word, startMs + step * index) }
    }

    private fun stampMs(match: MatchResult): Long {
        val minutes = match.groupValues[1].toLongOrNull() ?: 0L
        val seconds = match.groupValues[2].toLongOrNull() ?: 0L
        val fracRaw = match.groupValues.getOrNull(3).orEmpty()
        val fracMs = if (fracRaw.isEmpty()) 0L else fracRaw.padEnd(3, '0').take(3).toLongOrNull() ?: 0L
        return minutes * 60_000L + seconds * 1_000L + fracMs
    }
}
