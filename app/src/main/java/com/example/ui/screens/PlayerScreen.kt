package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.PlaybackUiState
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.RepeatModeState
import com.example.model.UserPlaylist
import com.example.model.computeMiniEqBandsFrom10
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.ColorfulSpectrumVisualizer
import com.example.ui.components.VerticalEqSlider
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun PlayerScreen(
    playbackState: PlaybackUiState,
    spectrumBars: FloatArray,
    isFavorite: Boolean,
    showLyricsSetting: Boolean,
    currentLyrics: String?,
    playlists: List<UserPlaylist>,
    onBack: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: (String, Long) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateLibrary: () -> Unit,
    onNavigateEqualizer: () -> Unit,
    onNavigateEffects: () -> Unit,
    onNavigatePartyMode: () -> Unit,
    onNavigateRingtoneMaker: (Long?) -> Unit,
    onNavigateCarMode: () -> Unit,
    onNavigateSpeedPitch: () -> Unit,
    onNavigateEditTrack: (Long?) -> Unit,
    onNavigateShareTrack: (Long?) -> Unit,
    onNavigateCastToTv: () -> Unit,
    onNavigateFloatingPlayer: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier,
    equalizerState: EqualizerState = EqualizerState(),
    onMiniEqBandChange: (Int, Float) -> Unit = { _, _ -> },
    onSelectEqPreset: (EqPreset) -> Unit = {},
    onNavigateAbRepeat: () -> Unit = {},
    onNavigateVocalRemover: () -> Unit = {},
    onNavigateSongCutter: (Long?) -> Unit = {},
) {
    val colors = LocalRetumberoColors.current
    val track = playbackState.currentTrack

    var menuExpanded by remember { mutableStateOf(false) }
    var showingLyricsPanel by remember { mutableStateOf(false) }
    var showMiniEq by remember { mutableStateOf(false) }
    var showAddPlaylistDialog by remember { mutableStateOf(false) }

    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    var isDraggingSeek by remember { mutableStateOf(false) }
    var dragSeekFraction by remember { mutableFloatStateOf(0f) }
    val currentFraction = if (isDraggingSeek) {
        dragSeekFraction
    } else {
        (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F1614),
                        colors.background,
                        Color(0xFF0B0B0D),
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Bar: Back, RETUMBERO RD, More menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("player_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = colors.textSecondary,
                    )
                }

                Text(
                    text = stringResource(R.string.app_name),
                    color = colors.accent,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.2.sp,
                )

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("player_more_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Opciones del reproductor",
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
                                        if (showingLyricsPanel) "Ver portada" else "Ver letra de canción",
                                        color = colors.textPrimary,
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lyrics, null, tint = colors.accent)
                                },
                                onClick = {
                                    menuExpanded = false
                                    showingLyricsPanel = !showingLyricsPanel
                                },
                            )
                        }
                        if (track != null && playlists.isNotEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Añadir a lista", color = colors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PlaylistAdd, null, tint = colors.accent)
                                },
                                onClick = {
                                    menuExpanded = false
                                    showAddPlaylistDialog = true
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Efectos de sonido", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = colors.accent)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateEffects()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Modo Fiesta", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = colors.accentBright)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigatePartyMode()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Repetir A–B", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Repeat, null, tint = colors.accentBright)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateAbRepeat()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Quita la voz (Modo Pista)", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.RecordVoiceOver, null, tint = colors.accent)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateVocalRemover()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Recortar canción", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.ContentCut, null, tint = colors.accentBright)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateSongCutter(track?.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Crear tono", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.ContentCut, null, tint = colors.accent)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateRingtoneMaker(track?.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Velocidad y tono", color = colors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Speed, null, tint = colors.accentBright) },
                            onClick = {
                                menuExpanded = false
                                onNavigateSpeedPitch()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Editar canción", color = colors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, null, tint = colors.accent) },
                            onClick = {
                                menuExpanded = false
                                onNavigateEditTrack(track?.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Compartir canción", color = colors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Share, null, tint = colors.accentBright) },
                            onClick = {
                                menuExpanded = false
                                onNavigateShareTrack(track?.id)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Enviar a la TV", color = colors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Cast, null, tint = colors.accent) },
                            onClick = {
                                menuExpanded = false
                                onNavigateCastToTv()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Mini reproductor flotante", color = colors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.PictureInPictureAlt, null, tint = colors.accentBright) },
                            onClick = {
                                menuExpanded = false
                                onNavigateFloatingPlayer()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Modo Carro", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.DirectionsCar, null, tint = colors.accentBright)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateCarMode()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Ajustes", color = colors.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Settings, null, tint = colors.textSecondary)
                            },
                            onClick = {
                                menuExpanded = false
                                onNavigateSettings()
                            },
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.now_playing_eyebrow),
                color = colors.textSecondary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Centerpiece: Large Album Art OR Offline Lyrics Card
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .widthIn(max = 280.dp)
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = colors.accent.copy(alpha = 0.35f),
                        spotColor = colors.accent.copy(alpha = 0.4f),
                    )
                    .clickable(enabled = showLyricsSetting) {
                        showingLyricsPanel = !showingLyricsPanel
                    },
            ) {
                if (showingLyricsPanel && showLyricsSetting) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = "LETRA INCRUSTADA (LOCAL)",
                                color = colors.accent,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentLyrics ?: "Este archivo de audio no contiene letra incrustada (etiqueta ID3 USLT).\n\nArchivo: ${track?.filePath ?: "Local"}\nFormato: ${track?.formatLabel ?: "MP3"}",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                            )
                        }
                    }
                } else {
                    AlbumArtImage(
                        artUri = track?.albumArtUri,
                        contentDescription = "Portada grande de ${track?.title ?: "canción"}",
                        cornerRadius = 18.dp,
                        iconSize = 72.dp,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Track Title & Artist
            Text(
                text = track?.title ?: "Ninguna canción seleccionada",
                color = colors.textPrimary,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = track?.artist ?: "Selecciona una pista de tu teléfono",
                color = colors.textSecondary,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Live Multi-Color Animated Bar Visualizer
            ColorfulSpectrumVisualizer(
                spectrumBars = spectrumBars,
                isPlaying = playbackState.isPlaying,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Progress Slider + Timestamps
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
                    inactiveTrackColor = Color(0xFF2C2C34),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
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
                    color = colors.textSecondary,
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

            Spacer(modifier = Modifier.height(10.dp))

            // 5 Transport Controls: Shuffle, Prev, Play/Pause, Next, Repeat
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
                        modifier = Modifier.size(26.dp),
                    )
                }

                IconButton(
                    onClick = onPreviousClick,
                    modifier = Modifier.testTag("player_btn_previous"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(34.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.accentBright, colors.accent, colors.accentDeep)
                            )
                        )
                        .testTag("player_btn_play_pause")
                        .clickable(onClick = onPlayPauseClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pausar" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp),
                    )
                }

                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier.testTag("player_btn_next"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Siguiente",
                        tint = colors.textPrimary,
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
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Favorito, Mini Ecualizador, A-B, Modo Pista y Letra (Pantalla 52)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showLyricsSetting) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (showingLyricsPanel) colors.accent.copy(alpha = 0.2f) else colors.surfaceElevated)
                                .clickable { showingLyricsPanel = !showingLyricsPanel }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lyrics,
                                contentDescription = "Ver letra",
                                tint = if (showingLyricsPanel) colors.accent else colors.textSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showingLyricsPanel) "Portada" else "Letra",
                                color = if (showingLyricsPanel) colors.accent else colors.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (showMiniEq) colors.accent else colors.surfaceElevated)
                            .border(
                                1.dp,
                                if (showMiniEq) colors.accentBright else colors.border,
                                RoundedCornerShape(10.dp),
                            )
                            .testTag("player_mini_eq_toggle")
                            .clickable { showMiniEq = !showMiniEq }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Mini ecualizador",
                            tint = if (showMiniEq) Color.White else colors.accentBright,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Mini EQ",
                            color = if (showMiniEq) Color.White else colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceElevated)
                            .testTag("player_ab_shortcut")
                            .clickable(onClick = onNavigateAbRepeat)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "A–B",
                            color = colors.accentBright,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceElevated)
                            .testTag("player_vocal_remover_shortcut")
                            .clickable(onClick = onNavigateVocalRemover)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Pista",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("player_favorite_button")
                        .clickable(enabled = track != null, onClick = onToggleFavorite)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) colors.accentBright else colors.accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.favorite_label),
                        color = if (isFavorite) colors.accentBright else colors.textSecondary,
                        fontSize = 10.5.sp,
                    )
                }
            }

            // Panel deslizable de Mini Ecualizador (5 bandas macro + presets + acceso completo)
            AnimatedVisibility(visible = showMiniEq) {
                val miniLabels = listOf("Bajos", "Med.B", "Medios", "Med.A", "Brillos")
                val miniValues = computeMiniEqBandsFrom10(equalizerState.bandGainsDb)
                val panelShape = RoundedCornerShape(14.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 6.dp)
                        .clip(panelShape)
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.accent.copy(alpha = 0.5f), panelShape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "MINI ECUALIZADOR",
                            color = colors.accentBright,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(EqPreset.BACHATA, EqPreset.FLAT, EqPreset.URBANO).forEach { preset ->
                                val active = equalizerState.preset == preset
                                Text(
                                    text = preset.label,
                                    color = if (active) Color.White else colors.textSecondary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) colors.accent else colors.surface)
                                        .clickable { onSelectEqPreset(preset) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        miniLabels.forEachIndexed { idx, lbl ->
                            VerticalEqSlider(
                                label = lbl,
                                gainDb = miniValues.getOrElse(idx) { 0f },
                                enabled = equalizerState.enabled,
                                onGainChange = { db -> onMiniEqBandChange(idx, db) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .testTag("mini_eq_open_full_btn")
                            .clickable(onClick = onNavigateEqualizer)
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Ecualizador completo",
                            color = colors.accentBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        // Player Quick Bottom Navigation (Inicio, Buscar, Biblioteca, Ecualizador — matching PDF page 3)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            HorizontalDivider(thickness = 0.8.dp, color = colors.border.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                PlayerQuickTab(
                    label = "Inicio",
                    icon = Icons.Rounded.Home,
                    active = true,
                    onClick = onNavigateHome,
                    modifier = Modifier.weight(1f),
                )
                PlayerQuickTab(
                    label = "Buscar",
                    icon = Icons.Outlined.Search,
                    active = false,
                    onClick = onNavigateSearch,
                    modifier = Modifier.weight(1f),
                )
                PlayerQuickTab(
                    label = "Biblioteca",
                    icon = Icons.Outlined.LibraryMusic,
                    active = false,
                    onClick = onNavigateLibrary,
                    modifier = Modifier.weight(1f),
                )
                PlayerQuickTab(
                    label = "Ecualizador",
                    icon = Icons.Rounded.Equalizer,
                    active = false,
                    onClick = onNavigateEqualizer,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showAddPlaylistDialog && track != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddPlaylistDialog = false },
            containerColor = colors.surfaceElevated,
            title = {
                Text("Añadir a lista", color = colors.textPrimary, fontWeight = FontWeight.Bold)
            },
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
                            Text(playlist.name, color = colors.textPrimary, fontSize = 15.sp)
                            Text(
                                "${playlist.trackIds.size} canciones",
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showAddPlaylistDialog = false },
                ) {
                    Text("Cerrar", color = colors.accent)
                }
            },
        )
    }
}

@Composable
private fun PlayerQuickTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val tint = if (active) colors.accent else colors.textSecondary
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
