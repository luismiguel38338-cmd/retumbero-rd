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
 * Plantillas visuales de las letras animadas: las SIETE del video de
 * referencia que enseñó el dueño, en su mismo orden y con sus mismos
 * nombres («Ancho», «Chuyin», «Lluvia», «Burbuja», «CRT», «Prohibida»,
 * «Garabato»), y después dos extras de la casa («Clásica» y «Neón»).
 * Cada una define fondo, color de las líneas en reposo, color de la línea
 * actual, color de la palabra resaltada y estilo de fuente. Un color en
 * `null` significa «usa el color de acento elegido en Ajustes».
 *
 * OJO con las claves guardadas: la plantilla que en la v1.4.0 se llamaba
 * «Vino» es la misma que el video llama «Chuyin»; su clave persistida sigue
 * siendo "vino" para que quien la guardó en la v1.4.0 la siga viendo
 * elegida (ahora con el nombre del video) sin perder su elección.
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
    /** Lluvia: rayas verticales tenues dibujadas detrás de la letra. */
    val rain: Boolean = false,
    /** Texto pesado: líneas en negrita fuerte y la actual en extra-negrita. */
    val heavyText: Boolean = false,
    /** Multiplicador del tamaño de letra propio de la plantilla. */
    val sizeScale: Float = 1f,
) {
    ANCHO(
        key = "ancho",
        label = "Ancho",
        background = Color(0xFF101013),
        dimColor = Color(0xFF9A9AA2),
        currentColor = Color.White,
        highlightColor = null,
        fontFamily = PlusJakartaFamily,
        heavyText = true,
        sizeScale = 1.5f,
    ),
    CHUYIN(
        // La clave guardada NO cambia ("vino" de la v1.4.0): solo cambia el
        // nombre visible, que ahora es el del video: «Chuyin».
        key = "vino",
        label = "Chuyin",
        background = Color(0xFF2B0A10),
        dimColor = Color(0xFF8A5A44),
        currentColor = Color(0xFFFFC94D),
        highlightColor = Color(0xFFFFF3C4),
        fontFamily = SpaceGroteskFamily,
    ),
    LLUVIA(
        key = "lluvia",
        label = "Lluvia",
        background = Color(0xFF131A22),
        dimColor = Color(0xFF5E7488),
        currentColor = Color(0xFFDCEBF5),
        highlightColor = Color(0xFF38E1FF),
        fontFamily = PlusJakartaFamily,
        rain = true,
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
    CRT(
        key = "crt",
        label = "CRT",
        background = Color.Black,
        dimColor = Color(0xFF1E7A34),
        currentColor = Color(0xFF39FF5A),
        highlightColor = Color(0xFFE2FFB0),
        fontFamily = JetBrainsMonoFamily,
    ),
    PROHIBIDA(
        key = "prohibida",
        label = "Prohibida",
        background = Color.Black,
        dimColor = Color(0xFF6E1420),
        currentColor = Color(0xFFFF2E3E),
        highlightColor = Color.White,
        fontFamily = SpaceGroteskFamily,
        heavyText = true,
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
    CLASICA(
        key = "clasica",
        label = "Clásica",
        background = Color(0xFF121215),
        dimColor = Color(0xFF8E8E96),
        currentColor = Color.White,
        highlightColor = null,
        fontFamily = PlusJakartaFamily,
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
            entries.firstOrNull { it.key == key }
                ?: entries.firstOrNull { it.label.equals(key, ignoreCase = true) }
                ?: CLASICA
    }
}

/**
 * Fondo de la vista de letras (sección «Fondo» de Personalizar):
 * «Del tema» usa el fondo propio de la plantilla elegida; «Negro» pone
 * negro puro; «Transparente» deja ver lo que hay detrás en el reproductor
 * (el fondo de la aplicación, incluida la foto personalizada si hay una).
 */
enum class LyricsBackgroundMode(
    val key: String,
    val label: String,
) {
    TEMA(key = "tema", label = "Del tema"),
    NEGRO(key = "negro", label = "Negro"),
    TRANSPARENTE(key = "transparente", label = "Transparente");

    companion object {
        fun fromKey(key: String?): LyricsBackgroundMode =
            entries.firstOrNull { it.key == key } ?: TEMA
    }
}
