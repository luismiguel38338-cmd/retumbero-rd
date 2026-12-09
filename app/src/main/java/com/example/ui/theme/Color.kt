package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta oficial RETUMBÓN RD: fondo negro puro y acento rojo profesional
val RetumberoOrange = Color(0xFFE51919)
val RetumberoOrangeBright = Color(0xFFFF3636)
val RetumberoOrangeDeep = Color(0xFF9F0A0A)

val ObsidianBg = Color(0xFF000000)
val CharcoalSurface = Color(0xFF121215)
val ElevatedCard = Color(0xFF1A1A1E)
val SubtleBorder = Color(0xFF28282F)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA2A2AC)
val TextMuted = Color(0xFF6C6C75)

val LedScreenBg = Color(0xFF050507)
val LedAmberGlow = Color(0xFFFF3636)
val LedAmberDim = Color(0xFF3A0C0C)

// Fondo profundo de paneles compartidos (selector DSP, carátulas): antes repetido como literal en varios componentes
val PanelDeepBg = Color(0xFF0E0E12)

/**
 * Colores de acento elegibles en Ajustes. «Rojo LM» reproduce exactamente la
 * paleta histórica para que una instalación existente no cambie al actualizar.
 */
enum class AppAccentColor(
    val key: String,
    val label: String,
    val accent: Color,
    val accentBright: Color,
    val accentDeep: Color,
) {
    ROJO_LM(
        key = "rojo_lm",
        label = "Rojo LM",
        accent = RetumberoOrange,
        accentBright = RetumberoOrangeBright,
        accentDeep = RetumberoOrangeDeep,
    ),
    AZUL(
        key = "azul",
        label = "Azul",
        accent = Color(0xFF1677FF),
        accentBright = Color(0xFF57A8FF),
        accentDeep = Color(0xFF0A3D91),
    ),
    VERDE(
        key = "verde",
        label = "Verde",
        accent = Color(0xFF00A676),
        accentBright = Color(0xFF35D99A),
        accentDeep = Color(0xFF00684E),
    ),
    MORADO(
        key = "morado",
        label = "Morado",
        accent = Color(0xFF7C4DFF),
        accentBright = Color(0xFFB388FF),
        accentDeep = Color(0xFF3D1A9E),
    ),
    DORADO(
        key = "dorado",
        label = "Dorado",
        accent = Color(0xFFC99700),
        accentBright = Color(0xFFFFC72C),
        accentDeep = Color(0xFF755600),
    ),
    CELESTE(
        key = "celeste",
        label = "Celeste",
        accent = Color(0xFF00A8C5),
        accentBright = Color(0xFF4DD0E1),
        accentDeep = Color(0xFF005B6E),
    );

    companion object {
        fun fromKey(key: String?): AppAccentColor =
            entries.firstOrNull { it.key == key } ?: ROJO_LM
    }
}
