package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackUiState
import com.example.lyrics.LyricsBackgroundMode
import com.example.lyrics.LyricsContent
import com.example.lyrics.LyricsTemplate
import com.example.model.RepeatModeState
import com.example.model.SleepTimerOption
import com.example.model.UserPlaylist
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.AnimatedLyricsView
import com.example.ui.components.AppPanelCard
import com.example.ui.components.LyricsPersonalizeSheet
import com.example.ui.components.CustomBackgroundBackdrop
import com.example.ui.components.RetumbonSecondaryButton
import com.example.ui.components.formatSleepRemaining
import com.example.ui.components.BottomNavTab
import com.example.ui.components.RetumberoBottomBar
import com.example.ui.components.RetumbonLogo
import com.example.ui.components.formatDurationMs
import com.example.ui.navigation.RetumberoRoute
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily

/**
 * Pantalla 3 (PDF pág. 5): REPRODUCTOR (INICIO).
 * - Barra superior: logo discreto + "RETUMBÓN RD", carpeta y menú de opciones (...)
 * - Etiqueta "Ahora reproduciendo"
 * - Portada grande cuadrada con bordes redondeados
 * - Título y artista centrados + botón favorito sutil
 * - Barra de progreso roja con tiempos
 * - Controles: Aleatorio, Anterior, Pausa/Reproducir en círculo rojo, Siguiente, Repetir
 * - Dos accesos directos inferiores: DSP (Motor de bajo) y ECUALIZADOR (31 bandas)
 * - Barra fija inferior con 5 pestañas: INICIO · MI MÚSICA · BUSCAR · DSP · AJUSTES
 */
@Composable
fun PlayerScreen(
    customBackgroundUri: String? = null,
    playbackState: PlaybackUiState,
    playbackErrorMessage: String?,
    isFavorite: Boolean,
    showLyricsSetting: Boolean,
    currentLyrics: String?,
    lyricsContent: LyricsContent = LyricsContent.None,
    lyricsTemplateKey: String = "clasica",
    lyricsBackgroundModeKey: String = "tema",
    lyricsTextSizeStep: Int = 1,
    lyricsSyncOffsetMs: Long = 0L,
    onLyricsTemplateChange: (String) -> Unit = {},
    onLyricsBackgroundModeChange: (String) -> Unit = {},
    onLyricsTextSizeChange: (Int) -> Unit = {},
    onLyricsSyncOffsetChange: (Long) -> Unit = {},
    playlists: List<UserPlaylist>,
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: (String, Long) -> Unit,
    onSpeedPitchChange: (Float, Int) -> Unit,
    onStartSleepTimer: (Int, Boolean) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onNavigateBassEngine: () -> Unit,
    onNavigateEqualizer: () -> Unit,
    onNavigateEffects: () -> Unit,
    onNavigateFolders: () -> Unit,
    onNavigateToolsHub: () -> Unit,
    onNavigatePartyMode: () -> Unit,
    onNavigateRingtoneMaker: (Long?) -> Unit,
    onNavigateCarMode: () -> Unit,
    onNavigateSpeedPitch: () -> Unit,
    onNavigateEditTrack: (Long?) -> Unit,
    onNavigateShareTrack: (Long?) -> Unit,
    onNavigateCastToTv: () -> Unit,
    onNavigateFloatingPlayer: () -> Unit,
    onNavigateAbRepeat: () -> Unit,
    onNavigateVocalRemover: () -> Unit,
    onNavigateSongCutter: (Long?) -> Unit,
    onNavigateTab: (RetumberoRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val track = playbackState.currentTrack
    val context = LocalContext.current

    var menuExpanded by remember { mutableStateOf(false) }
    var showingLyricsPanel by remember { mutableStateOf(false) }
    var showLyricsPersonalize by remember { mutableStateOf(false) }
    val lyricsTemplate = LyricsTemplate.fromKey(lyricsTemplateKey)
    val lyricsBackgroundMode = LyricsBackgroundMode.fromKey(lyricsBackgroundModeKey)
    var showAddPlaylistDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    var isDraggingSeek by remember { mutableStateOf(false) }
    var dragSeekFraction by remember { mutableFloatStateOf(0f) }
    val currentFraction = if (isDraggingSeek) {
        dragSeekFraction
    } else {
        (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("player_screen"),
    ) {
        CustomBackgroundBackdrop(backgroundUri = customBackgroundUri)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (customBackgroundUri.isNullOrBlank()) {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0A0A0C),
                                    Color.Black,
                                    Color.Black,
                                )
                            )
                        )
                    } else {
                        Modifier
                    }
                )
                .windowInsetsPadding(WindowInsets.statusBars),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Encabezado superior: Logo + RETUMBÓN RD a la izquierda; Carpeta y Opciones a la derecha
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RetumbonLogo(size = 24.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("RETUMBÓN ") }
                            withStyle(SpanStyle(color = colors.accentBright)) { append("RD") }
                        },
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.8.sp,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateFolders,
                        modifier = Modifier.testTag("player_folders_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = "Carpetas",
                            tint = colors.textSecondary,
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("player_more_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Opciones",
                                tint = colors.textSecondary,
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = colors.surfaceElevated,
                        ) {
                            if (showLyricsSetting) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (showingLyricsPanel) "Ver portada" else "Ver letras",
                                            color = Color.White,
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.Lyrics, null, tint = colors.accentBright) },
                                    onClick = {
                                        menuExpanded = false
                                        showingLyricsPanel = !showingLyricsPanel
                                    },
                                )
                            }
                            if (track != null && playlists.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Añadir a lista", color = Color.White) },
                                    leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = colors.accentBright) },
                                    onClick = {
                                        menuExpanded = false
                                        showAddPlaylistDialog = true
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Efectos espaciales", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateEffects()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Centro de herramientas", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Apps, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateToolsHub()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Modo Fiesta", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, tint = colors.accent) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigatePartyMode()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Modo Carro", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.DirectionsCar, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateCarMode()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Repetir A–B", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Repeat, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateAbRepeat()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Quita la voz (Pista)", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.RecordVoiceOver, null, tint = colors.accent) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateVocalRemover()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Recortar canción", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.ContentCut, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateSongCutter(track?.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Crear tono", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.ContentCut, null, tint = colors.accent) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateRingtoneMaker(track?.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Velocidad y tono", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Speed, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    showSpeedDialog = true
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (playbackState.sleepTimerRemainingSec > 0 || playbackState.sleepTimerEndOfTrack) {
                                            "Temporizador activo"
                                        } else {
                                            "Temporizador"
                                        },
                                        color = Color.White,
                                    )
                                },
                                leadingIcon = { Icon(Icons.Rounded.Timer, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    showSleepDialog = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Editar canción", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null, tint = colors.accent) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateEditTrack(track?.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Compartir canción", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Share, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    val current = track
                                    if (current != null) {
                                        // Compartir directo con el selector del sistema (mismo patrón que la ficha de compartir)
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "audio/*"
                                            putExtra(Intent.EXTRA_STREAM, current.contentUri)
                                            putExtra(Intent.EXTRA_SUBJECT, "${current.title} — ${current.artist}")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(shareIntent, "Compartir canción"))
                                        }
                                    } else {
                                        onNavigateShareTrack(null)
                                    }
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Enviar a TV", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.Cast, null, tint = colors.accent) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateCastToTv()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Mini reproductor flotante", color = Color.White) },
                                leadingIcon = { Icon(Icons.Rounded.PictureInPictureAlt, null, tint = colors.accentBright) },
                                onClick = {
                                    menuExpanded = false
                                    onNavigateFloatingPlayer()
                                },
                            )
                        }
                    }
                }
            }

            // "Ahora reproduciendo" alineado a la izquierda sobre la portada
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ahora reproduciendo",
                    color = colors.textSecondary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (playbackErrorMessage != null) {
                    Text(
                        text = playbackErrorMessage,
                        color = colors.accentBright,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (!hasAudioPermission) {
                    Text(
                        text = "Permitir música local",
                        color = colors.accentBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onRequestAudioPermission),
                    )
                }
            }

            // Portada grande cuadrada o letra local al tocar. Al reproducir crece
            // un poco y su sombra se hace más presente; al pausar se relaja.
            val artworkScale by animateFloatAsState(
                targetValue = if (playbackState.isPlaying) 1f else 0.965f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
                label = "playerArtworkScale",
            )
            val artworkShadow by animateDpAsState(
                targetValue = if (playbackState.isPlaying) 30.dp else 18.dp,
                animationSpec = spring(stiffness = Spring.StiffnessLow),
                label = "playerArtworkShadow",
            )
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 344.dp)
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = artworkScale
                        scaleY = artworkScale
                    }
                    .shadow(
                        elevation = artworkShadow,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = Color.Black,
                        spotColor = colors.accent.copy(alpha = 0.30f),
                    )
                    .clickable(enabled = showLyricsSetting) {
                        showingLyricsPanel = !showingLyricsPanel
                    },
            ) {
                if (showingLyricsPanel && showLyricsSetting) {
                    // Letras animadas (v1.4.0): ocupan el área de la portada; al
                    // tocarlas se abre la hoja «Personalizar». El clic lo consume
                    // la propia vista, así que no vuelve a la portada.
                    AnimatedLyricsView(
                        content = lyricsContent,
                        positionMs = playbackState.positionMs,
                        template = lyricsTemplate,
                        backgroundMode = lyricsBackgroundMode,
                        textSizeStep = lyricsTextSizeStep,
                        syncOffsetMs = lyricsSyncOffsetMs,
                        accentColor = colors.accent,
                        accentBrightColor = colors.accentBright,
                        onPersonalizeClick = { showLyricsPersonalize = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AlbumArtImage(
                        artUri = track?.albumArtUri,
                        contentDescription = "Portada de ${track?.title ?: "canción"}",
                        cornerRadius = 24.dp,
                        iconSize = 80.dp,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Título + Artista + Corazón favorito sutil
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = track?.title ?: "Sin canción seleccionada",
                        color = Color.White,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = track?.artist ?: "Toca Mi Música para reproducir del teléfono",
                        color = colors.textPrimary.copy(alpha = 0.78f),
                        fontSize = 15.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    enabled = track != null,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("player_favorite_button"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) colors.accentBright else colors.textMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Barra de progreso roja + tiempos
            Slider(
                value = currentFraction,
                onValueChange = { frac ->
                    isDraggingSeek = true
                    dragSeekFraction = frac
                },
                onValueChangeFinished = {
                    isDraggingSeek = false
                    onSeekTo((dragSeekFraction * durationMs).toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = colors.accentBright,
                    activeTrackColor = colors.accent,
                    inactiveTrackColor = Color(0xFF28282E),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .testTag("player_seek_slider"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDurationMs(
                        if (isDraggingSeek) (dragSeekFraction * durationMs).toLong()
                        else playbackState.positionMs
                    ),
                    color = colors.accentBright,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                )
                Text(
                    text = formatDurationMs(playbackState.durationMs),
                    color = colors.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5 controles de transporte: Aleatorio, Anterior, Pausa/Play círculo rojo, Siguiente, Repetir
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.testTag("player_btn_shuffle"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Aleatorio",
                        tint = if (playbackState.shuffleEnabled) colors.accentBright else colors.textSecondary,
                        modifier = Modifier.size(24.dp),
                    )
                }

                IconButton(
                    onClick = onPreviousClick,
                    modifier = Modifier.testTag("player_btn_previous"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }

                val playInteraction = remember { MutableInteractionSource() }
                val playPressed by playInteraction.collectIsPressedAsState()
                val playScale by animateFloatAsState(
                    targetValue = if (playPressed) 0.92f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "playerPlayPressScale",
                )
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .graphicsLayer {
                            scaleX = playScale
                            scaleY = playScale
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.accentBright, colors.accent, colors.accentDeep)
                            )
                        )
                        .testTag("player_btn_play_pause")
                        .clickable(
                            interactionSource = playInteraction,
                            indication = null,
                            onClick = onPlayPauseClick,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // Transformación moderna: el icono se transforma (fundido + escala), no se corta.
                    AnimatedContent(
                        targetState = playbackState.isPlaying,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.75f)) togetherWith
                                (fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.75f))
                        },
                        label = "playerPlayPauseIcon",
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playing) "Pausar" else "Reproducir",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier.testTag("player_btn_next"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Siguiente",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }

                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier.testTag("player_btn_repeat"),
                ) {
                    Icon(
                        imageVector = if (playbackState.repeatMode == RepeatModeState.ONE) {
                            Icons.Rounded.RepeatOne
                        } else {
                            Icons.Rounded.Repeat
                        },
                        contentDescription = "Repetir",
                        tint = if (playbackState.repeatMode != RepeatModeState.OFF) {
                            colors.accentBright
                        } else {
                            colors.textSecondary
                        },
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Dos accesos directos: DSP (Motor de bajo) y ECUALIZADOR (31 bandas)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PlayerDspShortcutButton(
                    label = "DSP",
                    icon = Icons.Rounded.GraphicEq,
                    onClick = onNavigateBassEngine,
                    testTag = "player_shortcut_dsp",
                    modifier = Modifier.weight(1f),
                )
                PlayerDspShortcutButton(
                    label = "ECUALIZADOR",
                    icon = Icons.Rounded.Equalizer,
                    onClick = onNavigateEqualizer,
                    testTag = "player_shortcut_equalizer",
                    modifier = Modifier.weight(1f),
                )
            }

            // Controles de la canción agrupados en una sola tarjeta.
            AppPanelCard(modifier = Modifier.padding(bottom = 14.dp)) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showLyricsSetting) {
                        RetumbonSecondaryButton(
                            text = if (showingLyricsPanel) "Ver portada" else "Letras",
                            icon = Icons.Rounded.Lyrics,
                            onClick = { showingLyricsPanel = !showingLyricsPanel },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "player_card_lyrics",
                        )
                    }
                    RetumbonSecondaryButton(
                        text = "Velocidad y tono",
                        icon = Icons.Rounded.Speed,
                        onClick = { showSpeedDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "player_card_speed_pitch",
                    )
                    RetumbonSecondaryButton(
                        text = "Compartir canción",
                        icon = Icons.Rounded.Share,
                        onClick = { onNavigateShareTrack(track?.id) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "player_card_share",
                    )
                    RetumbonSecondaryButton(
                        text = if (playbackState.sleepTimerRemainingSec > 0 || playbackState.sleepTimerEndOfTrack) {
                            "Temporizador activo"
                        } else {
                            "Temporizador"
                        },
                        icon = Icons.Rounded.Timer,
                        onClick = { showSleepDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "player_card_sleep_timer",
                    )
                }
            }
        }

        // Barra fija inferior con 5 pestañas: INICIO · MI MÚSICA · BUSCAR · DSP · AJUSTES
            RetumberoBottomBar(
                currentTab = BottomNavTab.HOME,
                onTabSelected = onNavigateTab,
            )
        }
    }

    if (showLyricsPersonalize) {
        LyricsPersonalizeSheet(
            templateKey = lyricsTemplateKey,
            backgroundModeKey = lyricsBackgroundModeKey,
            textSizeStep = lyricsTextSizeStep,
            syncOffsetMs = lyricsSyncOffsetMs,
            accentColor = colors.accent,
            accentBrightColor = colors.accentBright,
            onTemplateChange = onLyricsTemplateChange,
            onBackgroundModeChange = onLyricsBackgroundModeChange,
            onTextSizeChange = onLyricsTextSizeChange,
            onSyncOffsetChange = onLyricsSyncOffsetChange,
            onDismiss = { showLyricsPersonalize = false },
        )
    }

    if (showSpeedDialog) {
        var speedDraft by remember { mutableFloatStateOf(playbackState.playbackSpeed) }
        var pitchDraft by remember { mutableStateOf(playbackState.pitchSemitones) }
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Velocidad y tono", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "Velocidad: ${"%.2f".format(speedDraft)}x",
                        color = colors.accentBright,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Slider(
                        value = speedDraft,
                        onValueChange = { v ->
                            speedDraft = v
                            onSpeedPitchChange(v, pitchDraft)
                        },
                        valueRange = 0.5f..2.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentBright,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = Color(0xFF28282E),
                        ),
                        modifier = Modifier.testTag("player_speed_slider"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tono: ${if (pitchDraft > 0) "+" else ""}$pitchDraft semitonos",
                        color = colors.accentBright,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Slider(
                        value = pitchDraft.toFloat(),
                        onValueChange = { v ->
                            pitchDraft = v.toInt()
                            onSpeedPitchChange(speedDraft, pitchDraft)
                        },
                        valueRange = -6f..6f,
                        steps = 11,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentBright,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = Color(0xFF28282E),
                        ),
                        modifier = Modifier.testTag("player_pitch_slider"),
                    )
                    TextButton(
                        onClick = {
                            speedDraft = 1.0f
                            pitchDraft = 0
                            onSpeedPitchChange(1.0f, 0)
                        },
                    ) {
                        Text("Restablecer (1.00x · 0 semitonos)", color = colors.accentBright)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text("Listo", color = colors.accentBright, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (showSleepDialog) {
        val timerActive = playbackState.sleepTimerRemainingSec > 0 || playbackState.sleepTimerEndOfTrack
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Temporizador", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    if (timerActive) {
                        Text(
                            text = if (playbackState.sleepTimerEndOfTrack) {
                                "Activo: pausa al terminar la canción"
                            } else {
                                "Activo: quedan ${formatSleepRemaining(playbackState.sleepTimerRemainingSec)}"
                            },
                            color = colors.accentBright,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    SleepTimerOption.entries.filter { it.minutes > 0 }.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onStartSleepTimer(option.minutes, false)
                                    showSleepDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Timer, null, tint = colors.accentBright)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(option.label, color = Color.White, fontSize = 15.sp)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onStartSleepTimer(0, true)
                                showSleepDialog = false
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Timer, null, tint = colors.accentBright)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Al terminar la canción", color = Color.White, fontSize = 15.sp)
                    }
                    if (timerActive) {
                        TextButton(
                            onClick = {
                                onCancelSleepTimer()
                                showSleepDialog = false
                            },
                        ) {
                            Text("Apagar temporizador", color = colors.accentBright)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSleepDialog = false }) {
                    Text("Cerrar", color = colors.accentBright)
                }
            },
        )
    }

    if (showAddPlaylistDialog && track != null) {
        AlertDialog(
            onDismissRequest = { showAddPlaylistDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Añadir a lista", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    playlists.forEach { playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAddToPlaylist(playlist.id, track.id)
                                    showAddPlaylistDialog = false
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(playlist.name, color = Color.White, fontSize = 15.sp)
                            Text("${playlist.trackIds.size} canciones", color = colors.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddPlaylistDialog = false }) {
                    Text("Cerrar", color = colors.accentBright)
                }
            },
        )
    }
}

@Composable
private fun PlayerDspShortcutButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    RetumbonSecondaryButton(
        text = label,
        icon = icon,
        onClick = onClick,
        modifier = modifier.height(48.dp),
        testTag = testTag,
    )
}
