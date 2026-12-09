package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lyrics.LyricsBackgroundMode
import com.example.lyrics.LyricsContent
import com.example.lyrics.LyricsTemplate
import com.example.ui.theme.LocalRetumberoColors

/**
 * Vista de LETRAS ANIMADAS del reproductor (v1.4.0): ocupa el área de la
 * portada. La línea actual va grande, con la palabra que suena resaltada en el
 * color de acento (o el de la plantilla); las demás líneas se ven atenuadas y
 * la lista se desplaza sola siguiendo la reproducción. Tocar la vista abre la
 * hoja «Personalizar». Solo muestra letra guardada localmente (.lrc vecino o
 * incrustada); si no hay, lo dice con honestidad.
 */
@Composable
fun AnimatedLyricsView(
    content: LyricsContent,
    positionMs: Long,
    template: LyricsTemplate,
    backgroundMode: LyricsBackgroundMode = LyricsBackgroundMode.TEMA,
    textSizeStep: Int,
    syncOffsetMs: Long,
    accentColor: Color,
    accentBrightColor: Color,
    onPersonalizeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentColor = template.currentColor ?: accentBrightColor
    val highlightColor = template.highlightColor ?: accentColor
    // Sección «Fondo»: el fondo propio de la plantilla, negro puro, o
    // transparente (deja ver el fondo del reproductor, foto incluida).
    val backdrop = when (backgroundMode) {
        LyricsBackgroundMode.TEMA -> template.background
        LyricsBackgroundMode.NEGRO -> Color.Black
        LyricsBackgroundMode.TRANSPARENTE -> Color.Transparent
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(backdrop)
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .clickable(onClick = onPersonalizeClick)
            .testTag("player_lyrics_view"),
    ) {
        if (template.rain) {
            RainStreaks(modifier = Modifier.fillMaxSize())
        }
        when (content) {
            is LyricsContent.Synced -> SyncedLyricsList(
                lines = content.lines,
                sourceLabel = if (content.fromSidecar) "Archivo .lrc" else "Letra incrustada",
                positionMs = positionMs,
                template = template,
                textSizeStep = textSizeStep,
                syncOffsetMs = syncOffsetMs,
                currentColor = currentColor,
                highlightColor = highlightColor,
            )

            is LyricsContent.Plain -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                LyricsHeader(
                    sourceLabel = "Letra incrustada · sin tiempos",
                    template = template,
                    currentColor = currentColor,
                    highlightColor = highlightColor,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = content.text,
                    color = currentColor,
                    fontFamily = template.fontFamily,
                    fontSize = plainFontSize(textSizeStep, template.sizeScale),
                    lineHeight = plainFontSize(textSizeStep, template.sizeScale) * 1.45f,
                )
            }

            LyricsContent.None -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Esta canción no tiene letra guardada. Si agregas un archivo .lrc " +
                        "con el mismo nombre junto a la canción, aquí se verá animada.",
                    color = currentColor.copy(alpha = 0.85f),
                    fontFamily = template.fontFamily,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Chip «Personalizar» siempre visible sobre la letra.
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onPersonalizeClick)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = "Personalizar letras",
                tint = highlightColor,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Personalizar",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun LyricsHeader(
    sourceLabel: String,
    template: LyricsTemplate,
    currentColor: Color,
    highlightColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "LETRAS · ${template.label.uppercase()}",
            color = highlightColor,
            fontFamily = template.fontFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = sourceLabel,
            color = currentColor.copy(alpha = 0.55f),
            fontSize = 10.5.sp,
        )
    }
}

@Composable
private fun SyncedLyricsList(
    lines: List<com.example.lyrics.LyricLine>,
    sourceLabel: String,
    positionMs: Long,
    template: LyricsTemplate,
    textSizeStep: Int,
    syncOffsetMs: Long,
    currentColor: Color,
    highlightColor: Color,
) {
    val effectivePosMs = positionMs + syncOffsetMs
    val currentIndex = remember(lines, effectivePosMs) {
        // Última línea cuyo inicio ya pasó; -1 si aún no empieza la primera.
        var found = -1
        var lo = 0
        var hi = lines.lastIndex
        while (lo <= hi) {
            val mid = (lo + hi) / 2
            if (lines[mid].startMs <= effectivePosMs) {
                found = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        found
    }

    val listState = rememberLazyListState()
    LaunchedEffect(lines) {
        runCatching { listState.scrollToItem(0) }
    }
    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0) {
            val viewport = listState.layoutInfo.viewportSize.height
            val offset = if (viewport > 0) -(viewport / 3) else -160
            runCatching { listState.animateScrollToItem(currentIndex, offset) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp)) {
            LyricsHeader(
                sourceLabel = sourceLabel,
                template = template,
                currentColor = currentColor,
                highlightColor = highlightColor,
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(lines, key = { index, line -> "$index-${line.startMs}" }) { index, line ->
                val isCurrent = index == currentIndex
                LyricLineItem(
                    text = line.text,
                    words = line.words,
                    isCurrent = isCurrent,
                    effectivePosMs = effectivePosMs,
                    template = template,
                    textSizeStep = textSizeStep,
                    currentColor = currentColor,
                    highlightColor = highlightColor,
                )
            }
        }
    }
}

@Composable
private fun LyricLineItem(
    text: String,
    words: List<com.example.lyrics.LyricWord>,
    isCurrent: Boolean,
    effectivePosMs: Long,
    template: LyricsTemplate,
    textSizeStep: Int,
    currentColor: Color,
    highlightColor: Color,
) {
    val fontSize = if (isCurrent) {
        currentFontSize(textSizeStep, template.sizeScale)
    } else {
        otherFontSize(textSizeStep, template.sizeScale)
    }
    val glowShadow = if (template.glow && isCurrent) {
        Shadow(color = highlightColor, blurRadius = 18f)
    } else {
        null
    }

    val lineContent: @Composable () -> Unit = {
        if (isCurrent && words.isNotEmpty()) {
            val currentWordIndex = words.indexOfLast { it.startMs <= effectivePosMs }
            val annotated = buildAnnotatedString {
                words.forEachIndexed { wordIndex, word ->
                    val wordColor = when {
                        wordIndex == currentWordIndex -> highlightColor
                        wordIndex < currentWordIndex -> currentColor
                        else -> currentColor.copy(alpha = 0.45f)
                    }
                    withStyle(
                        SpanStyle(
                            color = wordColor,
                            fontWeight = if (wordIndex == currentWordIndex) {
                                FontWeight.ExtraBold
                            } else {
                                FontWeight.Bold
                            },
                        )
                    ) { append(word.text) }
                    if (wordIndex < words.lastIndex) append(" ")
                }
            }
            Text(
                text = annotated,
                fontFamily = template.fontFamily,
                fontSize = fontSize,
                lineHeight = fontSize * 1.3f,
                style = TextStyle(shadow = glowShadow),
            )
        } else {
            Text(
                text = text,
                color = if (isCurrent) currentColor else template.dimColor,
                fontFamily = template.fontFamily,
                fontSize = fontSize,
                lineHeight = fontSize * 1.3f,
                fontWeight = when {
                    isCurrent && template.heavyText -> FontWeight.ExtraBold
                    isCurrent -> FontWeight.Bold
                    template.heavyText -> FontWeight.Bold
                    else -> FontWeight.Medium
                },
                style = TextStyle(shadow = glowShadow),
            )
        }
    }

    if (template.bubble) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isCurrent) template.bubbleColorCurrent else template.bubbleColor)
                .padding(horizontal = 13.dp, vertical = 9.dp),
        ) {
            lineContent()
        }
    } else {
        lineContent()
    }
}

private fun currentFontSize(step: Int, scale: Float): androidx.compose.ui.unit.TextUnit =
    when (step.coerceIn(0, 2)) {
        0 -> 19.sp
        2 -> 28.sp
        else -> 23.sp
    } * scale

private fun otherFontSize(step: Int, scale: Float): androidx.compose.ui.unit.TextUnit =
    when (step.coerceIn(0, 2)) {
        0 -> 14.sp
        2 -> 19.sp
        else -> 16.sp
    } * scale

private fun plainFontSize(step: Int, scale: Float): androidx.compose.ui.unit.TextUnit =
    when (step.coerceIn(0, 2)) {
        0 -> 14.sp
        2 -> 19.sp
        else -> 16.sp
    } * scale

/**
 * Rayas de lluvia de la plantilla «Lluvia»: líneas verticales cortas y
 * tenues en azul pálido, fijas (sin animación, para no gastar batería),
 * generadas una sola vez con una semilla fija para que no salten entre
 * recomposiciones.
 */
@Composable
private fun RainStreaks(modifier: Modifier = Modifier) {
    val streaks = remember {
        val rnd = kotlin.random.Random(20261209)
        List(46) {
            floatArrayOf(
                rnd.nextFloat(), // x (fracción del ancho)
                rnd.nextFloat(), // y (fracción del alto)
                0.05f + rnd.nextFloat() * 0.11f, // largo (fracción del alto)
                0.06f + rnd.nextFloat() * 0.16f, // alfa
            )
        }
    }
    val streakColor = Color(0xFF9FC6DE)
    Canvas(modifier = modifier) {
        streaks.forEach { s ->
            val x = s[0] * size.width
            val y = s[1] * size.height
            drawLine(
                color = streakColor.copy(alpha = s[3]),
                start = Offset(x, y),
                end = Offset(x - size.height * 0.012f, y + s[2] * size.height),
                strokeWidth = 1.4f,
            )
        }
    }
}

/**
 * Hoja «Personalizar» de las letras (v1.4.1), organizada como el panel del
 * video de referencia, con sus cuatro secciones en el mismo orden:
 * «Diseño» (las plantillas, con los nombres del video), «Fondo» (el fondo
 * de la vista de letras), «Texto» (tamaño en 3 pasos) y «Sync» (ajuste de
 * sincronización en pasos de 0,5 s). Todo se guarda al momento en DataStore.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsPersonalizeSheet(
    templateKey: String,
    backgroundModeKey: String = "tema",
    textSizeStep: Int,
    syncOffsetMs: Long,
    accentColor: Color,
    accentBrightColor: Color,
    onTemplateChange: (String) -> Unit,
    onBackgroundModeChange: (String) -> Unit = {},
    onTextSizeChange: (Int) -> Unit,
    onSyncOffsetChange: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalRetumberoColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding(),
        ) {
            Text(
                text = "Personalizar letras",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Diseño, fondo, texto y sincronización de la letra animada.",
                color = colors.textSecondary,
                fontSize = 13.sp,
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Diseño",
                color = accentBrightColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            LyricsTemplate.entries.chunked(3).forEach { rowTemplates ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowTemplates.forEach { template ->
                        val selected = template.key == templateKey
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onTemplateChange(template.key) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(template.background)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) accentColor else colors.textMuted.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Aa",
                                    color = template.currentColor ?: accentBrightColor,
                                    fontFamily = template.fontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = template.label,
                                color = if (selected) Color.White else colors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                    repeat(3 - rowTemplates.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Fondo",
                color = accentBrightColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "«Del tema» usa el fondo de la plantilla. «Transparente» deja ver el fondo del reproductor (tu foto, si pusiste una).",
                color = colors.textSecondary,
                fontSize = 12.5.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LyricsBackgroundMode.entries.forEach { mode ->
                    val selected = mode.key == backgroundModeKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) accentColor else colors.surfaceElevated)
                            .clickable { onBackgroundModeChange(mode.key) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.label,
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Texto",
                color = accentBrightColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                listOf("Pequeño", "Mediano", "Grande").forEachIndexed { step, label ->
                    val selected = step == textSizeStep
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) accentColor else colors.surfaceElevated)
                            .clickable { onTextSizeChange(step) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Sync",
                color = accentBrightColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Si la letra va adelantada o atrasada, muévela aquí. Se aplica a todas las canciones.",
                color = colors.textSecondary,
                fontSize = 12.5.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = { onSyncOffsetChange((syncOffsetMs - 500L).coerceIn(-30_000L, 30_000L)) }) {
                    Text("− 0,5 s", color = accentBrightColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = formatSyncOffset(syncOffsetMs),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = { onSyncOffsetChange((syncOffsetMs + 500L).coerceIn(-30_000L, 30_000L)) }) {
                    Text("+ 0,5 s", color = accentBrightColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (syncOffsetMs != 0L) {
                TextButton(onClick = { onSyncOffsetChange(0L) }) {
                    Text("Restablecer sincronización", color = colors.textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("Listo", color = accentBrightColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

private fun formatSyncOffset(offsetMs: Long): String {
    if (offsetMs == 0L) return "0,0 s"
    val sign = if (offsetMs > 0) "+" else "−"
    val seconds = kotlin.math.abs(offsetMs) / 1000.0
    return "$sign${"%.1f".format(seconds).replace('.', ',')} s"
}
