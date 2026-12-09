package com.example.lyrics

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaFamily
import com.example.ui.theme.SpaceGroteskFamily

/** Una palabra de la letra con su instante de inicio (ms desde el inicio de la canción). */
data class LyricWord(
    val text: String,
    val startMs: Long,
)

/**
 * Una línea de letra sincronizada. [words] siempre trae tiempos: los reales de las
 * etiquetas `<mm:ss.xx>` cuando el archivo las tiene, o repartidos de forma pareja
 * entre el inicio de esta línea y el de la siguiente cuando no las tiene.
 */
data class LyricLine(
    val startMs: Long,
    val text: String,
    val words: List<LyricWord>,
)

/**
 * Resultado honesto de cargar la letra de una pista. Las únicas fuentes son
 * locales: el archivo `.lrc` vecino o la letra incrustada en el propio audio.
 * Nunca se descarga ni se inventa letra de internet.
 */
sealed interface LyricsContent {
    /** Letra con tiempos línea a línea (y palabra a palabra). */
    data class Synced(val lines: List<LyricLine>, val fromSidecar: Boolean) : LyricsContent

    /** Letra sin tiempos: se muestra como texto fijo desplazable. */
    data class Plain(val text: String) : LyricsContent

    /** La pista no trae letra guardada en ninguna fuente local. */
    data object None : LyricsContent
}

/**
 * Plantillas visuales de las letras animadas (como el panel «Personalizar» del
 * video de referencia): cada una define fondo, color de las líneas en reposo,
 * color de la línea actual, color de la palabra resaltada y estilo de fuente.
 * Un color en `null` significa «usa el color de acento elegido en Ajustes».
 */
enum class LyricsTemplate(
    val key: String,
    val label: String,
    val background: Color,
    val dimColor: Color,
    val currentColor: Color?,
    val highlightColor: Color?,
    val fontFamily: FontFamily,
    val bubble: Boolean = false,
    val bubbleColor: Color = Color.Transparent,
    val bubbleColorCurrent: Color = Color.Transparent,
    val glow: Boolean = false,
) {
    CLASICA(
        key = "clasica",
        label = "Clásica",
        background = Color(0xFF121215),
        dimColor = Color(0xFF8E8E96),
        currentColor = Color.White,
        highlightColor = null,
        fontFamily = PlusJakartaFamily,
    ),
    VINO(
        key = "vino",
        label = "Vino",
        background = Color(0xFF2B0A10),
        dimColor = Color(0xFF9C7263),
        currentColor = Color(0xFFF5E7C6),
        highlightColor = Color(0xFFFFC94D),
        fontFamily = SpaceGroteskFamily,
    ),
    CRT(
        key = "crt",
        label = "CRT",
        background = Color.Black,
        dimColor = Color(0xFF1E7A34),
        currentColor = Color(0xFF39FF5A),
        highlightColor = Color(0xFFE2FFB0),
        fontFamily = JetBrainsMonoFamily,
    ),
    BURBUJA(
        key = "burbuja",
        label = "Burbuja",
        background = Color(0xFF0B141A),
        dimColor = Color.White,
        currentColor = Color.White,
        highlightColor = Color(0xFF8CF5C8),
        fontFamily = PlusJakartaFamily,
        bubble = true,
        bubbleColor = Color(0xFF1F2C34),
        bubbleColorCurrent = Color(0xFF005C4B),
    ),
    GARABATO(
        key = "garabato",
        label = "Garabato",
        background = Color(0xFFF7EFDD),
        dimColor = Color(0xFFA68B64),
        currentColor = Color(0xFF2E1F10),
        highlightColor = Color(0xFFC0392B),
        fontFamily = FontFamily.Cursive,
    ),
    NEON(
        key = "neon",
        label = "Neón",
        background = Color.Black,
        dimColor = Color(0xFF55555F),
        currentColor = null,
        highlightColor = Color.White,
        fontFamily = SpaceGroteskFamily,
        glow = true,
    );

    companion object {
        fun fromKey(key: String?): LyricsTemplate =
            entries.firstOrNull { it.key == key } ?: CLASICA
    }
}
