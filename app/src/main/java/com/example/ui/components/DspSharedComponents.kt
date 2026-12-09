package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackUiState
import com.example.ui.navigation.RetumberoRoute
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.PanelDeepBg
import com.example.ui.theme.SpaceGroteskFamily
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest

enum class DspRackTab(val label: String, val route: RetumberoRoute, val testTag: String) {
    MOTOR("MOTOR", RetumberoRoute.BassEngine, "dsp_rack_tab_motor"),
    EQ31("EQ 31", RetumberoRoute.Equalizer, "dsp_rack_tab_eq31"),
    ESPACIAL("ESPACIAL", RetumberoRoute.Effects, "dsp_rack_tab_espacial"),
}

/**
 * Selector superior del Rack DSP (MOTOR · EQ 31 · ESPACIAL) para alternar
 * rápidamente entre las pantallas 4, 5 y 6 dentro de la pestaña DSP.
 */
@Composable
fun DspRackSwitcher(
    activeTab: DspRackTab,
    onSelectRoute: (RetumberoRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val containerShape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(PanelDeepBg)
            .border(1.dp, Color(0xFF22222A), containerShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DspRackTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val pillShape = RoundedCornerShape(11.dp)
            // Transformación moderna: cada pastilla se hunde al tacto con resorte y el
            // color del texto se anima al activarse.
            val pillInteraction = remember { MutableInteractionSource() }
            val pillPressed by pillInteraction.collectIsPressedAsState()
            val pillScale by animateFloatAsState(
                targetValue = if (pillPressed) 0.94f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "dspPillPressScale",
            )
            val pillTextColor by animateColorAsState(
                targetValue = if (selected) Color.White else colors.textSecondary,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "dspPillTextColor",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .clip(pillShape)
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(colors.accent, colors.accentDeep))
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .testTag(tab.testTag)
                    .clickable(interactionSource = pillInteraction, indication = null) {
                        if (!selected) onSelectRoute(tab.route)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab.label,
                    color = pillTextColor,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Mini reproductor inferior oscuro estilo PDF págs. 6–8 para controlar la canción
 * en curso sin salir del rack DSP o de Búsqueda.
 */
@Composable
fun DspCompactMiniPlayer(
    playbackState: PlaybackUiState,
    isFavorite: Boolean,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onBarClick: () -> Unit,
    modifier: Modifier = Modifier,
    showPreviousAndLabel: Boolean = false,
) {
    val colors = LocalRetumberoColors.current
    val track = playbackState.currentTrack
    val cardShape = RoundedCornerShape(14.dp)

    // Transformación moderna: el botón circular de reproducción se hunde al tacto y el
    // icono Play/Pausa se transforma con fundido + escala (ambas variantes de la tarjeta).
    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dspMiniPlayPressScale",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(cardShape)
            .background(Color(0xFF121216))
            .border(1.dp, Color(0xFF26262E), cardShape)
            .testTag("dsp_mini_player")
            .clickable(onClick = onBarClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlbumArtImage(
            artUri = track?.albumArtUri,
            contentDescription = track?.let { "Portada de ${it.title}" } ?: "Sin canción",
            cornerRadius = 8.dp,
            iconSize = 18.dp,
            modifier = Modifier.size(42.dp),
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            if (showPreviousAndLabel) {
                Text(
                    text = "REPRODUCIENDO AHORA",
                    color = colors.accentBright,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.7.sp,
                )
            }
            Text(
                text = track?.title ?: "Sin canción seleccionada",
                color = colors.textPrimary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val artistAndTime = if (track != null) {
                "${track.artist} · ${formatDurationMs(playbackState.positionMs)} / ${formatDurationMs(playbackState.durationMs)}"
            } else {
                "Elige una canción en Mi Música"
            }
            Text(
                text = artistAndTime,
                color = colors.textSecondary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        if (showPreviousAndLabel) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(colors.accentBright, colors.accent))
                    )
                    .testTag("dsp_mini_play_pause")
                    .clickable(interactionSource = playInteraction, indication = null, onClick = onPlayPauseClick),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = playbackState.isPlaying,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.75f)) togetherWith
                            (fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.75f))
                    },
                    label = "dspMiniPlayPauseIcon",
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Pausar" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(
                onClick = onPreviousClick,
                modifier = Modifier
                    .size(34.dp)
                    .testTag("dsp_mini_prev"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Anterior",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onNextClick,
                modifier = Modifier
                    .size(34.dp)
                    .testTag("dsp_mini_next"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Siguiente",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            IconButton(
                onClick = onPlayPauseClick,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("dsp_mini_play_pause"),
            ) {
                AnimatedContent(
                    targetState = playbackState.isPlaying,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.75f)) togetherWith
                            (fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.75f))
                    },
                    label = "dspMiniPlayPauseIconAlt",
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Pausar" else "Reproducir",
                        tint = colors.accentBright,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            IconButton(
                onClick = onNextClick,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("dsp_mini_next"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Siguiente",
                    tint = colors.accentBright,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("dsp_mini_favorite"),
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorita",
                    tint = if (isFavorite) colors.accentBright else colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}


/**
 * Fondo personalizado de las pantallas principales. La imagen se dibuja a
 * pantalla completa y encima va una capa negra al 62 %: el contenido sigue
 * siendo legible y, si el URI fue revocado o el archivo desapareció, se vuelve
 * al negro puro sin bloquear la pantalla.
 */
@Composable
fun CustomBackgroundBackdrop(
    backgroundUri: String?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    var loadFailed by remember(backgroundUri) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        if (!backgroundUri.isNullOrBlank() && !loadFailed) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(backgroundUri.toUri())
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f)),
            )
        }
    }
}

/** Encabezado de sección con el mismo lenguaje visual de tarjetas de la app. */
@Composable
fun AppSectionHeader(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = LocalRetumberoColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(colors.accent.copy(alpha = 0.16f))
                .border(1.dp, colors.accent.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accentBright,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.7.sp,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Tarjeta base reutilizable para agrupar controles sin duplicar estilos. */
@Composable
fun AppPanelCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalRetumberoColors.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface.copy(alpha = 0.96f))
            .border(1.dp, colors.border, shape),
    ) {
        content()
    }
}

@Composable
fun RetumbonPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    RetumbonAnimatedButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        primary = true,
        testTag = testTag,
    )
}

@Composable
fun RetumbonSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    RetumbonAnimatedButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        enabled = enabled,
        primary = false,
        testTag = testTag,
    )
}

@Composable
private fun RetumbonAnimatedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: ImageVector?,
    enabled: Boolean,
    primary: Boolean,
    testTag: String?,
) {
    val colors = LocalRetumberoColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "retumbonButtonPressScale",
    )
    val startColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.surfaceElevated
            primary && pressed -> colors.accentBright
            primary -> colors.accentBright
            pressed -> colors.accent.copy(alpha = 0.30f)
            else -> colors.surfaceElevated
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "retumbonButtonStartColor",
    )
    val endColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.surface
            primary -> colors.accentDeep
            pressed -> colors.accent.copy(alpha = 0.12f)
            else -> colors.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "retumbonButtonEndColor",
    )
    val shape = RoundedCornerShape(50)
    var taggedModifier = modifier
        .heightIn(min = 46.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(Brush.horizontalGradient(listOf(startColor, endColor)))
        .border(
            width = 1.dp,
            color = if (primary) colors.accentBright.copy(alpha = 0.65f) else colors.border,
            shape = shape,
        )
    if (testTag != null) taggedModifier = taggedModifier.testTag(testTag)
    taggedModifier = taggedModifier
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
        .padding(horizontal = 16.dp, vertical = 11.dp)

    Row(
        modifier = taggedModifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (primary || pressed) Color.White else colors.accentBright,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            color = if (enabled) Color.White else colors.textMuted,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            letterSpacing = 0.4.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Pastilla/botón compacto compartido para presets, filtros y acciones rápidas.
 * El degradado y el texto se animan cuando cambia la selección.
 */
@Composable
fun RetumbonAnimatedPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalRetumberoColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "retumbonPillPressScale",
    )
    val startColor by animateColorAsState(
        targetValue = if (selected) colors.accentBright else colors.surface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "retumbonPillStartColor",
    )
    val endColor by animateColorAsState(
        targetValue = if (selected) colors.accent else PanelDeepBg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "retumbonPillEndColor",
    )
    val shape = RoundedCornerShape(12.dp)
    var pillModifier = modifier
        .heightIn(min = 38.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(Brush.horizontalGradient(listOf(startColor, endColor)))
        .border(
            width = 1.dp,
            color = if (selected) colors.accentBright else colors.border,
            shape = shape,
        )
    if (testTag != null) pillModifier = pillModifier.testTag(testTag)
    Box(
        modifier = pillModifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Superficie/tarjeta pulsable compartida con la misma respuesta elástica. */
@Composable
fun RetumbonAnimatedCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalRetumberoColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "retumbonCardPressScale",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (pressed) colors.surfaceElevated else colors.surface,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "retumbonCardBackground",
    )
    val shape = RoundedCornerShape(18.dp)
    var cardModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(backgroundColor)
        .border(1.dp, colors.border, shape)
    if (testTag != null) cardModifier = cardModifier.testTag(testTag)
    Box(
        modifier = cardModifier.clickable(
            interactionSource = interaction,
            indication = null,
            onClick = onClick,
        ),
    ) {
        content()
    }
}
