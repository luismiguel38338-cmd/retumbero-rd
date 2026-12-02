package com.example.ui.screens

import android.speech.SpeechRecognizer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackUiState
import com.example.model.Album
import com.example.model.Artist
import com.example.model.GenreSummary
import com.example.model.Track
import com.example.model.UserPlaylist
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.MiniEqualizerBars
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily

/**
 * Pantalla 5 mejorada (PDF pág. 7): BIBLIOTECA limpia y espaciosa.
 * - Encabezado limpio "BIBLIOTECA" con iconos discretos de Ordenar, Nuevas y Herramientas
 * - Barra de búsqueda única con botón de búsqueda por voz si el teléfono lo soporta
 * - Pestañas subrayadas: Canciones, Álbumes, Artistas, Géneros, Listas
 * - Filas limpias: portada + título + insignia NUEVA (si aplica) + duración
 */
@Composable
fun LibraryScreen(
    focusSearchOnStart: Boolean,
    searchQuery: String,
    activeGenreFilter: String,
    tracks: List<Track>,
    allTracks: List<Track>,
    newTrackIds: Set<Long>,
    albums: List<Album>,
    artists: List<Artist>,
    genres: List<GenreSummary>,
    playlists: List<UserPlaylist>,
    favoriteIds: Set<Long>,
    playbackState: PlaybackUiState,
    onSearchQueryChange: (String) -> Unit,
    onClearGenreFilter: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayNextInQueue: (Track) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onCreatePlaylist: (String, Long?) -> Unit,
    onAddTrackToPlaylist: (String, Long) -> Unit,
    onRemoveTrackFromPlaylist: (String, Long) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onPlayPauseClick: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenVoiceSearch: () -> Unit,
    onOpenSortLibrary: () -> Unit,
    onOpenNewSongsScan: () -> Unit,
    onOpenGenresExplore: () -> Unit,
    onOpenSongCutter: (Long?) -> Unit,
    onOpenRingtoneMaker: (Long?) -> Unit,
    onEditTrack: (Long) -> Unit,
    onShareTrack: (Long) -> Unit,
    onOpenFolders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenToolsHub: () -> Unit,
    onRescanLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val context = LocalContext.current
    val voiceAvailable = remember(context) {
        runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
    }

    val tabs = listOf("Canciones", "Álbumes", "Artistas", "Géneros", "Listas")
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedAlbum by remember { mutableStateOf<Album?>(null) }
    var selectedArtist by remember { mutableStateOf<Artist?>(null) }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }

    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var pendingTrackForPlaylist by remember { mutableStateOf<Track?>(null) }
    var detailsTrack by remember { mutableStateOf<Track?>(null) }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusSearchOnStart) {
        if (focusSearchOnStart) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF151214), colors.background, colors.background)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
        ) {
            // Encabezado limpio con "BIBLIOTECA" centrado
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onOpenSortLibrary,
                        modifier = Modifier.testTag("library_sort_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Ordenar biblioteca",
                            tint = colors.textSecondary,
                        )
                    }
                    if (newTrackIds.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1E3F2B))
                                .border(1.dp, Color(0xFF39D98A).copy(alpha = 0.7f), RoundedCornerShape(50))
                                .clickable(onClick = onOpenNewSongsScan)
                                .testTag("library_new_badge_btn")
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "${newTrackIds.size} NUEVAS",
                                color = Color(0xFF39D98A),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }

                Text(
                    text = "BIBLIOTECA",
                    color = colors.textPrimary,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.align(Alignment.Center),
                )

                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onOpenNewSongsScan,
                        modifier = Modifier.testTag("library_new_songs_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NewReleases,
                            contentDescription = "Canciones nuevas",
                            tint = if (newTrackIds.isNotEmpty()) Color(0xFF39D98A) else colors.textSecondary,
                        )
                    }
                    IconButton(
                        onClick = onOpenToolsHub,
                        modifier = Modifier.testTag("library_more_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "Herramientas y opciones",
                            tint = colors.textSecondary,
                        )
                    }
                }
            }

            // Buscador limpio único + Micrófono opcional
            val searchShape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(46.dp)
                    .clip(searchShape)
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.55f), searchShape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Buscar",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Buscar en tu teléfono...",
                            color = colors.textMuted,
                            fontSize = 14.sp,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = colors.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("library_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Close, "Limpiar búsqueda", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                if (voiceAvailable) {
                    IconButton(
                        onClick = onOpenVoiceSearch,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("library_voice_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Buscar con la voz",
                            tint = colors.accentBright,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            if (activeGenreFilter != "Todas" && activeGenreFilter.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.accent.copy(alpha = 0.16f))
                        .clickable(onClick = onClearGenreFilter)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Filtro: $activeGenreFilter",
                        color = colors.accentBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Rounded.Close, "Quitar filtro", tint = colors.accentBright, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pestañas subrayadas al estilo minimalista PDF pág. 7
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedTab = idx
                                selectedAlbum = null
                                selectedArtist = null
                                selectedPlaylistId = null
                            }
                            .testTag("library_tab_$idx")
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else colors.textSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (selected) colors.accentBright else Color.Transparent),
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.7.dp, color = colors.border.copy(alpha = 0.4f))

            // Contenido principal según pestaña
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> {
                        if (tracks.isEmpty()) {
                            EmptyLibraryHint(
                                if (searchQuery.isBlank()) "No hay canciones en la memoria del teléfono."
                                else "Sin resultados para «$searchQuery»."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                items(tracks, key = { it.id }) { track ->
                                    CleanLibraryTrackRow(
                                        track = track,
                                        isActive = playbackState.currentTrack?.id == track.id,
                                        isPlaying = playbackState.isPlaying,
                                        isNew = track.id in newTrackIds,
                                        isFavorite = track.id in favoriteIds,
                                        onPlayClick = { onPlayTrack(track, tracks) },
                                        onPlayNext = { onPlayNextInQueue(track) },
                                        onToggleFavorite = { onToggleFavorite(track.id) },
                                        onAddToPlaylist = { pendingTrackForPlaylist = track },
                                        onCropSong = { onOpenSongCutter(track.id) },
                                        onMakeRingtone = { onOpenRingtoneMaker(track.id) },
                                        onEditTrack = { onEditTrack(track.id) },
                                        onShareTrack = { onShareTrack(track.id) },
                                        onShowDetails = { detailsTrack = track },
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        val activeAlbum = selectedAlbum
                        if (activeAlbum != null) {
                            val albumTracks = allTracks.filter {
                                it.albumId == activeAlbum.id && it.album == activeAlbum.title
                            }
                            DrillDownTrackList(
                                title = activeAlbum.title,
                                subtitle = "${activeAlbum.artist} • ${albumTracks.size} canciones",
                                tracks = albumTracks,
                                activeTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                newTrackIds = newTrackIds,
                                favoriteIds = favoriteIds,
                                onBack = { selectedAlbum = null },
                                onPlayAll = { albumTracks.firstOrNull()?.let { onPlayTrack(it, albumTracks) } },
                                onPlayTrack = { onPlayTrack(it, albumTracks) },
                                onPlayNext = onPlayNextInQueue,
                                onToggleFavorite = onToggleFavorite,
                                onAddToPlaylist = { pendingTrackForPlaylist = it },
                                onCropSong = { onOpenSongCutter(it.id) },
                                onMakeRingtone = { onOpenRingtoneMaker(it.id) },
                                onEditTrack = { onEditTrack(it.id) },
                                onShareTrack = { onShareTrack(it.id) },
                                onShowDetails = { detailsTrack = it },
                            )
                        } else {
                            val filteredAlbums = if (searchQuery.isBlank()) albums else {
                                val q = searchQuery.lowercase()
                                albums.filter { it.title.lowercase().contains(q) || it.artist.lowercase().contains(q) }
                            }
                            if (filteredAlbums.isEmpty()) {
                                EmptyLibraryHint("No hay álbumes para mostrar.")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(filteredAlbums, key = { "${it.id}_${it.title}" }) { album ->
                                        SimpleCollectionRow(
                                            title = album.title,
                                            subtitle = "${album.artist} • ${album.trackCount} canciones",
                                            artUri = album.artUri,
                                            fallbackIcon = Icons.Rounded.Album,
                                            onClick = { selectedAlbum = album },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        val activeArtist = selectedArtist
                        if (activeArtist != null) {
                            val artistTracks = allTracks.filter { it.artist == activeArtist.name }
                            DrillDownTrackList(
                                title = activeArtist.name,
                                subtitle = "${artistTracks.size} canciones",
                                tracks = artistTracks,
                                activeTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                newTrackIds = newTrackIds,
                                favoriteIds = favoriteIds,
                                onBack = { selectedArtist = null },
                                onPlayAll = { artistTracks.firstOrNull()?.let { onPlayTrack(it, artistTracks) } },
                                onPlayTrack = { onPlayTrack(it, artistTracks) },
                                onPlayNext = onPlayNextInQueue,
                                onToggleFavorite = onToggleFavorite,
                                onAddToPlaylist = { pendingTrackForPlaylist = it },
                                onCropSong = { onOpenSongCutter(it.id) },
                                onMakeRingtone = { onOpenRingtoneMaker(it.id) },
                                onEditTrack = { onEditTrack(it.id) },
                                onShareTrack = { onShareTrack(it.id) },
                                onShowDetails = { detailsTrack = it },
                            )
                        } else {
                            val filteredArtists = if (searchQuery.isBlank()) artists else {
                                val q = searchQuery.lowercase()
                                artists.filter { it.name.lowercase().contains(q) }
                            }
                            if (filteredArtists.isEmpty()) {
                                EmptyLibraryHint("No hay artistas para mostrar.")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(filteredArtists, key = { it.name }) { artist ->
                                        SimpleCollectionRow(
                                            title = artist.name,
                                            subtitle = "${artist.trackCount} canciones • ${artist.albumCount} álbumes",
                                            artUri = artist.sampleArtUri,
                                            fallbackIcon = Icons.Rounded.Person,
                                            onClick = { selectedArtist = artist },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TAB 3: Géneros (con acceso rápido a Pantalla 41 Explora por género)
                    3 -> {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                Button(
                                    onClick = onOpenGenresExplore,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.accent.copy(alpha = 0.2f),
                                        contentColor = colors.accentBright,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("library_open_genres_explore"),
                                ) {
                                    Text("Abrir vista visual de géneros (${genres.size})", fontWeight = FontWeight.Bold)
                                }
                            }
                            items(genres, key = { it.name }) { g ->
                                SimpleCollectionRow(
                                    title = g.name,
                                    subtitle = "${g.trackCount} canciones en tu teléfono",
                                    artUri = g.sampleArtUri,
                                    fallbackIcon = Icons.Rounded.Album,
                                    onClick = onOpenGenresExplore,
                                )
                            }
                        }
                    }

                    // TAB 4: Listas
                    else -> {
                        val activePlId = selectedPlaylistId
                        if (activePlId != null) {
                            val isFav = activePlId == "FAV"
                            val isRecent = activePlId == "RECENT"
                            val customPl = playlists.firstOrNull { it.id == activePlId }
                            val plTitle = when {
                                isFav -> "Favoritas"
                                isRecent -> "Añadidas recientemente"
                                else -> customPl?.name ?: "Lista"
                            }
                            val plTracks = when {
                                isFav -> allTracks.filter { it.id in favoriteIds }
                                isRecent -> allTracks.sortedByDescending { it.dateAdded }.take(25)
                                customPl != null -> customPl.trackIds.mapNotNull { id -> allTracks.firstOrNull { it.id == id } }
                                else -> emptyList()
                            }
                            DrillDownTrackList(
                                title = plTitle,
                                subtitle = "${plTracks.size} canciones",
                                tracks = plTracks,
                                activeTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                newTrackIds = newTrackIds,
                                favoriteIds = favoriteIds,
                                onBack = { selectedPlaylistId = null },
                                onPlayAll = { plTracks.firstOrNull()?.let { onPlayTrack(it, plTracks) } },
                                onPlayTrack = { onPlayTrack(it, plTracks) },
                                onPlayNext = onPlayNextInQueue,
                                onToggleFavorite = onToggleFavorite,
                                onAddToPlaylist = { pendingTrackForPlaylist = it },
                                onCropSong = { onOpenSongCutter(it.id) },
                                onMakeRingtone = { onOpenRingtoneMaker(it.id) },
                                onEditTrack = { onEditTrack(it.id) },
                                onShareTrack = { onShareTrack(it.id) },
                                onShowDetails = { detailsTrack = it },
                                onRemoveFromPlaylist = if (customPl != null) {
                                    { tr -> onRemoveTrackFromPlaylist(customPl.id, tr.id) }
                                } else null,
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item {
                                    Button(
                                        onClick = {
                                            pendingTrackForPlaylist = null
                                            showCreatePlaylistDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.accent.copy(alpha = 0.2f),
                                            contentColor = colors.accentBright,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("library_new_playlist_button"),
                                    ) {
                                        Icon(Icons.Rounded.Add, null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Crear nueva lista", fontWeight = FontWeight.Bold)
                                    }
                                }
                                item {
                                    PlaylistCardRow("Favoritas", allTracks.count { it.id in favoriteIds }, Icons.Rounded.Favorite, { selectedPlaylistId = "FAV" })
                                }
                                item {
                                    PlaylistCardRow("Carpetas del teléfono", allTracks.map { it.folderPath }.distinct().size, Icons.Rounded.Folder, onOpenFolders)
                                }
                                item {
                                    PlaylistCardRow("Ajustes de biblioteca", 0, Icons.Rounded.Settings, onOpenSettings)
                                }
                                items(playlists, key = { it.id }) { pl ->
                                    PlaylistCardRow(pl.name, pl.trackIds.size, Icons.AutoMirrored.Rounded.QueueMusic, { selectedPlaylistId = pl.id }) {
                                        onDeletePlaylist(pl.id)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mini-reproductor inferior delgado
            playbackState.currentTrack?.let { currentTrack ->
                MiniPlayerBar(
                    track = currentTrack,
                    isPlaying = playbackState.isPlaying,
                    positionMs = playbackState.positionMs,
                    durationMs = playbackState.durationMs,
                    onPlayPauseClick = onPlayPauseClick,
                    onBarClick = onOpenPlayer,
                )
            }
        }
    }

    if (showCreatePlaylistDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Nueva lista", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Ej. Bachatas del Carro", color = colors.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accent,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        onCreatePlaylist(newName, pendingTrackForPlaylist?.id)
                        pendingTrackForPlaylist = null
                        showCreatePlaylistDialog = false
                    }
                }) { Text("Crear", color = colors.accent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showCreatePlaylistDialog = false }) { Text("Cancelar", color = colors.textSecondary) } },
        )
    }

    val trackToAdd = pendingTrackForPlaylist
    if (trackToAdd != null && !showCreatePlaylistDialog) {
        AlertDialog(
            onDismissRequest = { pendingTrackForPlaylist = null },
            containerColor = colors.surfaceElevated,
            title = { Text("Añadir a lista", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    playlists.forEach { pl ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onAddTrackToPlaylist(pl.id, trackToAdd.id)
                                pendingTrackForPlaylist = null
                            }.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(pl.name, color = colors.textPrimary, fontSize = 15.sp)
                            Text("${pl.trackIds.size}", color = colors.textSecondary)
                        }
                    }
                    HorizontalDivider(color = colors.border)
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showCreatePlaylistDialog = true }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = colors.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Crear lista nueva…", color = colors.accentBright, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { pendingTrackForPlaylist = null }) { Text("Cerrar", color = colors.textSecondary) } },
        )
    }

    detailsTrack?.let { dt ->
        AlertDialog(
            onDismissRequest = { detailsTrack = null },
            containerColor = colors.surfaceElevated,
            title = { Text(dt.title, color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Artista: ${dt.artist}", color = colors.textSecondary, fontSize = 13.5.sp)
                    Text("Álbum: ${dt.album}", color = colors.textSecondary, fontSize = 13.5.sp)
                    Text("Duración: ${formatDurationMs(dt.durationMs)}", color = colors.textSecondary, fontSize = 13.5.sp)
                    Text("Formato: ${dt.formatLabel}", color = colors.textSecondary, fontSize = 13.5.sp)
                }
            },
            confirmButton = { TextButton(onClick = { detailsTrack = null }) { Text("Listo", color = colors.accent) } },
        )
    }
}

@Composable
private fun CleanLibraryTrackRow(
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    isNew: Boolean,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onCropSong: () -> Unit,
    onMakeRingtone: () -> Unit,
    onEditTrack: () -> Unit,
    onShareTrack: () -> Unit,
    onShowDetails: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isActive) colors.accent.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onPlayClick)
            .testTag("library_track_${track.id}")
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlbumArtImage(
            artUri = track.albumArtUri,
            contentDescription = "Portada de ${track.title}",
            cornerRadius = 8.dp,
            iconSize = 20.dp,
            modifier = Modifier.size(46.dp),
        )
        if (isActive) {
            Spacer(modifier = Modifier.width(8.dp))
            MiniEqualizerBars(isPlaying = isPlaying)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = track.title,
                color = if (isActive) colors.accentBright else colors.textPrimary,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (isNew) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "NUEVA",
                    color = Color(0xFF0A1D13),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF39D98A))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = formatDurationMs(track.durationMs),
            color = if (isActive) colors.accentBright else colors.textSecondary,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.5.sp,
        )
        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.MoreVert, "Opciones", tint = colors.textMuted, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, containerColor = colors.surfaceElevated) {
                DropdownMenuItem(text = { Text("Reproducir siguiente", color = colors.textPrimary) }, onClick = { menuOpen = false; onPlayNext() })
                DropdownMenuItem(text = { Text(if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos", color = colors.textPrimary) }, onClick = { menuOpen = false; onToggleFavorite() })
                DropdownMenuItem(text = { Text("Añadir a lista", color = colors.textPrimary) }, leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = colors.accent) }, onClick = { menuOpen = false; onAddToPlaylist() })
                DropdownMenuItem(text = { Text("Recortar canción", color = colors.textPrimary) }, leadingIcon = { Icon(Icons.Rounded.ContentCut, null, tint = colors.accentBright) }, onClick = { menuOpen = false; onCropSong() })
                DropdownMenuItem(text = { Text("Crear tono", color = colors.textPrimary) }, onClick = { menuOpen = false; onMakeRingtone() })
                DropdownMenuItem(text = { Text("Editar canción", color = colors.textPrimary) }, leadingIcon = { Icon(Icons.Rounded.Edit, null, tint = colors.accent) }, onClick = { menuOpen = false; onEditTrack() })
                DropdownMenuItem(text = { Text("Compartir", color = colors.textPrimary) }, leadingIcon = { Icon(Icons.Rounded.Share, null, tint = colors.accentBright) }, onClick = { menuOpen = false; onShareTrack() })
                if (onRemoveFromPlaylist != null) {
                    DropdownMenuItem(text = { Text("Quitar de la lista", color = Color(0xFFFF6B6B)) }, onClick = { menuOpen = false; onRemoveFromPlaylist() })
                }
                DropdownMenuItem(text = { Text("Detalles", color = colors.textPrimary) }, onClick = { menuOpen = false; onShowDetails() })
            }
        }
    }
}

@Composable
private fun SimpleCollectionRow(
    title: String,
    subtitle: String,
    artUri: android.net.Uri?,
    fallbackIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val colors = LocalRetumberoColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (artUri != null) {
            AlbumArtImage(artUri = artUri, contentDescription = title, modifier = Modifier.size(50.dp))
        } else {
            Box(
                modifier = Modifier.size(50.dp).clip(CircleShape).background(colors.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(fallbackIcon, null, tint = colors.accentBright)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = colors.textSecondary, fontSize = 12.5.sp, maxLines = 1)
        }
    }
}

@Composable
private fun DrillDownTrackList(
    title: String,
    subtitle: String,
    tracks: List<Track>,
    activeTrackId: Long?,
    isPlaying: Boolean,
    newTrackIds: Set<Long>,
    favoriteIds: Set<Long>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onCropSong: (Track) -> Unit,
    onMakeRingtone: (Track) -> Unit,
    onEditTrack: (Track) -> Unit,
    onShareTrack: (Track) -> Unit,
    onShowDetails: (Track) -> Unit,
    onRemoveFromPlaylist: ((Track) -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", tint = colors.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
                Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
            }
            if (tracks.isNotEmpty()) {
                Button(onClick = onPlayAll, colors = ButtonDefaults.buttonColors(containerColor = colors.accent), shape = RoundedCornerShape(50)) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tocar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items(tracks, key = { it.id }) { track ->
                CleanLibraryTrackRow(
                    track = track,
                    isActive = activeTrackId == track.id,
                    isPlaying = isPlaying,
                    isNew = track.id in newTrackIds,
                    isFavorite = track.id in favoriteIds,
                    onPlayClick = { onPlayTrack(track) },
                    onPlayNext = { onPlayNext(track) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onAddToPlaylist = { onAddToPlaylist(track) },
                    onCropSong = { onCropSong(track) },
                    onMakeRingtone = { onMakeRingtone(track) },
                    onEditTrack = { onEditTrack(track) },
                    onShareTrack = { onShareTrack(track) },
                    onShowDetails = { onShowDetails(track) },
                    onRemoveFromPlaylist = onRemoveFromPlaylist?.let { fn -> { fn(track) } },
                )
            }
        }
    }
}

@Composable
private fun PlaylistCardRow(
    name: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier.fillMaxWidth().clip(shape).background(colors.surface).border(1.dp, colors.border.copy(alpha = 0.6f), shape).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(colors.accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = colors.accentBright)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            if (count > 0) Text("$count elementos", color = colors.textSecondary, fontSize = 12.5.sp)
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, "Eliminar lista", tint = colors.textMuted)
            }
        }
    }
}

@Composable
private fun EmptyLibraryHint(message: String) {
    val colors = LocalRetumberoColors.current
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text = message, color = colors.textSecondary, fontSize = 14.sp)
    }
}
