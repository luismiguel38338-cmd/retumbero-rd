package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.VideoLibrary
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.PlaybackUiState
import com.example.model.Album
import com.example.model.Artist
import com.example.model.Track
import com.example.model.UserPlaylist
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.MiniEqualizerBars
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalRetumberoColors
import com.example.ui.theme.SpaceGroteskFamily

@Composable
fun LibraryScreen(
    focusSearchOnStart: Boolean,
    searchQuery: String,
    tracks: List<Track>,
    allTracks: List<Track>,
    albums: List<Album>,
    artists: List<Artist>,
    playlists: List<UserPlaylist>,
    favoriteIds: Set<Long>,
    playbackState: PlaybackUiState,
    onSearchQueryChange: (String) -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onPlayNextInQueue: (Track) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onCreatePlaylist: (String, Long?) -> Unit,
    onAddTrackToPlaylist: (String, Long) -> Unit,
    onRemoveTrackFromPlaylist: (String, Long) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onPlayPauseClick: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenPartyMode: () -> Unit,
    onOpenSpeakerTest: () -> Unit,
    onOpenRingtoneMaker: (Long?) -> Unit,
    onOpenCarMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditTrack: (Long) -> Unit,
    onShareTrack: (Long) -> Unit,
    onOpenFolders: () -> Unit,
    onOpenDuplicates: () -> Unit,
    onOpenHiddenFolders: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenToolsHub: () -> Unit,
    onRescanLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalRetumberoColors.current
    val tabs = listOf("Canciones", "Álbumes", "Artistas", "Listas")
    var selectedTab by remember { mutableIntStateOf(0) }

    var selectedAlbum by remember { mutableStateOf<Album?>(null) }
    var selectedArtist by remember { mutableStateOf<Artist?>(null) }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) } // "FAV" or playlist.id

    var topMenuExpanded by remember { mutableStateOf(false) }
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
                    colors = listOf(
                        Color(0xFF171313),
                        colors.background,
                        colors.background,
                    )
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
            // Header: RETUMBERO RD + EQ quick button + More menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = colors.textPrimary,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    letterSpacing = 1.sp,
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenEqualizer,
                        modifier = Modifier.testTag("library_eq_shortcut"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Equalizer,
                            contentDescription = "Ecualizador",
                            tint = colors.textSecondary,
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { topMenuExpanded = true },
                            modifier = Modifier.testTag("library_more_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Opciones de biblioteca",
                                tint = colors.textSecondary,
                            )
                        }
                        DropdownMenu(
                            expanded = topMenuExpanded,
                            onDismissRequest = { topMenuExpanded = false },
                            containerColor = colors.surfaceElevated,
                        ) {
                            DropdownMenuItem(
                                text = { Text("Reescanear música", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Refresh, null, tint = colors.accent) },
                                onClick = {
                                    topMenuExpanded = false
                                    onRescanLibrary()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Nueva lista", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Add, null, tint = colors.accent) },
                                onClick = {
                                    topMenuExpanded = false
                                    pendingTrackForPlaylist = null
                                    showCreatePlaylistDialog = true
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Todas las herramientas", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Apps, null, tint = colors.accentBright) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenToolsHub()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Mis carpetas", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Folder, null, tint = colors.accent) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenFolders()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Videos del teléfono", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.VideoLibrary, null, tint = colors.accentBright) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenVideos()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Limpiar duplicados", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.CleaningServices, null, tint = colors.accent) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenDuplicates()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Carpetas ocultas", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.FolderOff, null, tint = colors.accent) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenHiddenFolders()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Modo Fiesta", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, tint = colors.accentBright) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenPartyMode()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Prueba de bocinas", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Speaker, null, tint = colors.accent) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenSpeakerTest()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Modo Carro", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.DirectionsCar, null, tint = colors.accentBright) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenCarMode()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Ajustes", color = colors.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Settings, null, tint = colors.textSecondary) },
                                onClick = {
                                    topMenuExpanded = false
                                    onOpenSettings()
                                },
                            )
                        }
                    }
                }
            }

            // Search Bar ("Buscar canciones, artistas…")
            val searchShape = RoundedCornerShape(50)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(46.dp)
                    .clip(searchShape)
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.6f), searchShape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Buscar",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            color = colors.textMuted,
                            fontSize = 14.sp,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("library_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpiar búsqueda",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Filter Tabs: Canciones, Álbumes, Artistas, Listas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    val pillShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(pillShape)
                            .background(if (selected) colors.accent else Color.Transparent)
                            .testTag("library_tab_$idx")
                            .clickable {
                                selectedTab = idx
                                selectedAlbum = null
                                selectedArtist = null
                                selectedPlaylistId = null
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else colors.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Content Area
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    // TAB 0: Canciones
                    0 -> {
                        if (tracks.isEmpty()) {
                            EmptyLibraryHint(
                                message = if (searchQuery.isBlank()) {
                                    "No hay canciones en la memoria del teléfono."
                                } else {
                                    "Sin resultados para «$searchQuery»."
                                },
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                items(tracks, key = { it.id }) { track ->
                                    LibraryTrackRow(
                                        track = track,
                                        isActive = playbackState.currentTrack?.id == track.id,
                                        isPlaying = playbackState.isPlaying,
                                        isFavorite = track.id in favoriteIds,
                                        onPlayClick = { onPlayTrack(track, tracks) },
                                        onPlayNext = { onPlayNextInQueue(track) },
                                        onToggleFavorite = { onToggleFavorite(track.id) },
                                        onAddToPlaylist = { pendingTrackForPlaylist = track },
                                        onMakeRingtone = { onOpenRingtoneMaker(track.id) },
                                        onEditTrack = { onEditTrack(track.id) },
                                        onShareTrack = { onShareTrack(track.id) },
                                        onShowDetails = { detailsTrack = track },
                                    )
                                }
                            }
                        }
                    }

                    // TAB 1: Álbumes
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
                                favoriteIds = favoriteIds,
                                onBack = { selectedAlbum = null },
                                onPlayAll = {
                                    albumTracks.firstOrNull()?.let { onPlayTrack(it, albumTracks) }
                                },
                                onPlayTrack = { onPlayTrack(it, albumTracks) },
                                onPlayNext = onPlayNextInQueue,
                                onToggleFavorite = onToggleFavorite,
                                onAddToPlaylist = { pendingTrackForPlaylist = it },
                                onMakeRingtone = { onOpenRingtoneMaker(it.id) },
                                onEditTrack = { onEditTrack(it.id) },
                                onShareTrack = { onShareTrack(it.id) },
                                onShowDetails = { detailsTrack = it },
                            )
                        } else {
                            val filteredAlbums = if (searchQuery.isBlank()) albums else {
                                val q = searchQuery.lowercase()
                                albums.filter {
                                    it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
                                }
                            }
                            if (filteredAlbums.isEmpty()) {
                                EmptyLibraryHint("No hay álbumes para mostrar.")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(filteredAlbums, key = { "${it.id}_${it.title}" }) { album ->
                                        val rowShape = RoundedCornerShape(14.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(rowShape)
                                                .background(colors.surface)
                                                .border(1.dp, colors.border.copy(alpha = 0.6f), rowShape)
                                                .clickable { selectedAlbum = album }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            AlbumArtImage(
                                                artUri = album.artUri,
                                                contentDescription = album.title,
                                                modifier = Modifier.size(54.dp),
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = album.title,
                                                    color = colors.textPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "${album.artist} • ${album.trackCount} canciones",
                                                    color = colors.textSecondary,
                                                    fontSize = 12.5.sp,
                                                    maxLines = 1,
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.Album,
                                                contentDescription = null,
                                                tint = colors.accent.copy(alpha = 0.8f),
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 2: Artistas
                    2 -> {
                        val activeArtist = selectedArtist
                        if (activeArtist != null) {
                            val artistTracks = allTracks.filter { it.artist == activeArtist.name }
                            DrillDownTrackList(
                                title = activeArtist.name,
                                subtitle = "${artistTracks.size} canciones • ${activeArtist.albumCount} álbumes",
                                tracks = artistTracks,
                                activeTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                favoriteIds = favoriteIds,
                                onBack = { selectedArtist = null },
                                onPlayAll = {
                                    artistTracks.firstOrNull()?.let { onPlayTrack(it, artistTracks) }
                                },
                                onPlayTrack = { onPlayTrack(it, artistTracks) },
                                onPlayNext = onPlayNextInQueue,
                                onToggleFavorite = onToggleFavorite,
                                onAddToPlaylist = { pendingTrackForPlaylist = it },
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
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(filteredArtists, key = { it.name }) { artist ->
                                        val rowShape = RoundedCornerShape(14.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(rowShape)
                                                .background(colors.surface)
                                                .border(1.dp, colors.border.copy(alpha = 0.6f), rowShape)
                                                .clickable { selectedArtist = artist }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.accent.copy(alpha = 0.18f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Person,
                                                    contentDescription = null,
                                                    tint = colors.accentBright,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = artist.name,
                                                    color = colors.textPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "${artist.trackCount} canciones • ${artist.albumCount} álbumes",
                                                    color = colors.textSecondary,
                                                    fontSize = 12.5.sp,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // TAB 3: Listas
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
                                customPl != null -> customPl.trackIds.mapNotNull { id ->
                                    allTracks.firstOrNull { it.id == id }
                                }
                                else -> emptyList()
                            }
                            DrillDownTrackList(
                                title = plTitle,
                                subtitle = "${plTracks.size} canciones",
                                tracks = plTracks,
                                activeTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                favoriteIds = favoriteIds,
                                onBack = { selectedPlaylistId = null },
                                onPlayAll = {
                                    plTracks.firstOrNull()?.let { onPlayTrack(it, plTracks) }
                                },
                                onPlayTrack = { onPlayTrack(it, plTracks) },
                                onPlayNext = onPlayNextInQueue,
                                onToggleFavorite = onToggleFavorite,
                                onAddToPlaylist = { pendingTrackForPlaylist = it },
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
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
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
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("library_new_playlist_button"),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Crear nueva lista", fontWeight = FontWeight.Bold)
                                    }
                                }

                                item {
                                    PlaylistCardRow(
                                        name = "Favoritas",
                                        count = allTracks.count { it.id in favoriteIds },
                                        icon = Icons.Rounded.Favorite,
                                        onClick = { selectedPlaylistId = "FAV" },
                                    )
                                }

                                item {
                                    PlaylistCardRow(
                                        name = "Añadidas recientemente",
                                        count = allTracks.size.coerceAtMost(25),
                                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                        onClick = { selectedPlaylistId = "RECENT" },
                                    )
                                }

                                items(playlists, key = { it.id }) { pl ->
                                    PlaylistCardRow(
                                        name = pl.name,
                                        count = pl.trackIds.size,
                                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                        onClick = { selectedPlaylistId = pl.id },
                                        onDelete = { onDeletePlaylist(pl.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fixed Mini-Player docked above bottom nav (PDF page 6)
            val currentTrack = playbackState.currentTrack
            if (currentTrack != null) {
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

    // Create Playlist Dialog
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
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreatePlaylist(newName, pendingTrackForPlaylist?.id)
                            pendingTrackForPlaylist = null
                            showCreatePlaylistDialog = false
                        }
                    },
                ) {
                    Text("Crear", color = colors.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancelar", color = colors.textSecondary)
                }
            },
        )
    }

    // Add Track to Playlist Dialog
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
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAddTrackToPlaylist(pl.id, trackToAdd.id)
                                    pendingTrackForPlaylist = null
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(pl.name, color = colors.textPrimary, fontSize = 15.sp)
                            Text("${pl.trackIds.size}", color = colors.textSecondary)
                        }
                    }
                    HorizontalDivider(color = colors.border)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCreatePlaylistDialog = true }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = colors.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Crear lista nueva…", color = colors.accentBright, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingTrackForPlaylist = null }) {
                    Text("Cerrar", color = colors.textSecondary)
                }
            },
        )
    }

    // Local File Details Dialog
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
                    if (!dt.filePath.isNullOrBlank()) {
                        Text("Archivo: ${dt.filePath}", color = colors.textMuted, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { detailsTrack = null }) {
                    Text("Listo", color = colors.accent)
                }
            },
        )
    }
}

@Composable
private fun LibraryTrackRow(
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onPlayNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onMakeRingtone: () -> Unit,
    onEditTrack: () -> Unit,
    onShareTrack: () -> Unit,
    onShowDetails: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isActive) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            colors.accent.copy(alpha = 0.22f),
                            colors.surfaceElevated,
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.Transparent)
                    )
                }
            )
            .then(
                if (isActive) {
                    Modifier.border(1.2.dp, colors.accent, shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onPlayClick)
            .testTag("library_track_${track.id}")
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AlbumArtImage(
            artUri = track.albumArtUri,
            contentDescription = "Portada de ${track.title}",
            cornerRadius = 8.dp,
            iconSize = 20.dp,
            modifier = Modifier.size(48.dp),
        )

        if (isActive) {
            Spacer(modifier = Modifier.width(10.dp))
            MiniEqualizerBars(isPlaying = isPlaying)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = if (isActive) Color.White else colors.textPrimary,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "— ${track.artist}",
                color = if (isActive) colors.textPrimary.copy(alpha = 0.85f) else colors.textSecondary,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = formatDurationMs(track.durationMs),
            color = if (isActive) colors.textPrimary else colors.textSecondary,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.5.sp,
        )

        Box {
            IconButton(
                onClick = { menuOpen = true },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Más opciones",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                containerColor = colors.surfaceElevated,
            ) {
                DropdownMenuItem(
                    text = { Text("Reproducir ahora", color = colors.textPrimary) },
                    onClick = {
                        menuOpen = false
                        onPlayClick()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Reproducir siguiente", color = colors.textPrimary) },
                    onClick = {
                        menuOpen = false
                        onPlayNext()
                    },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                            color = colors.textPrimary,
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onToggleFavorite()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Añadir a lista", color = colors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null, tint = colors.accent) },
                    onClick = {
                        menuOpen = false
                        onAddToPlaylist()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Crear tono con esta canción", color = colors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.ContentCut, null, tint = colors.accentBright) },
                    onClick = {
                        menuOpen = false
                        onMakeRingtone()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Editar canción", color = colors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.Edit, null, tint = colors.accent) },
                    onClick = {
                        menuOpen = false
                        onEditTrack()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Compartir canción", color = colors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.Share, null, tint = colors.accentBright) },
                    onClick = {
                        menuOpen = false
                        onShareTrack()
                    },
                )
                if (onRemoveFromPlaylist != null) {
                    DropdownMenuItem(
                        text = { Text("Quitar de esta lista", color = Color(0xFFFF6B6B)) },
                        onClick = {
                            menuOpen = false
                            onRemoveFromPlaylist()
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text("Detalles del archivo", color = colors.textPrimary) },
                    onClick = {
                        menuOpen = false
                        onShowDetails()
                    },
                )
            }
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
    favoriteIds: Set<Long>,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onPlayTrack: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (Track) -> Unit,
    onMakeRingtone: (Track) -> Unit,
    onEditTrack: (Track) -> Unit,
    onShareTrack: (Track) -> Unit,
    onShowDetails: (Track) -> Unit,
    onRemoveFromPlaylist: ((Track) -> Unit)? = null,
) {
    val colors = LocalRetumberoColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = colors.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
                Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
            }
            if (tracks.isNotEmpty()) {
                Button(
                    onClick = onPlayAll,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tocar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (tracks.isEmpty()) {
            EmptyLibraryHint("Esta lista aún no tiene canciones.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(tracks, key = { it.id }) { track ->
                    LibraryTrackRow(
                        track = track,
                        isActive = activeTrackId == track.id,
                        isPlaying = isPlaying,
                        isFavorite = track.id in favoriteIds,
                        onPlayClick = { onPlayTrack(track) },
                        onPlayNext = { onPlayNext(track) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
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
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.65f), shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = colors.accentBright)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("$count canciones", color = colors.textSecondary, fontSize = 12.5.sp)
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar lista", tint = colors.textMuted)
            }
        }
    }
}

@Composable
private fun EmptyLibraryHint(message: String) {
    val colors = LocalRetumberoColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            color = colors.textSecondary,
            fontSize = 14.sp,
        )
    }
}
