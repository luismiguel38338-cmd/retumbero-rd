package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.BottomNavTab
import com.example.ui.components.RetumberoBottomBar
import com.example.ui.navigation.RetumberoRoute
import com.example.ui.screens.CarModeScreen
import com.example.ui.screens.EffectsScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PartyModeScreen
import com.example.ui.screens.PermissionScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.RingtoneMakerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeakerTestScreen
import com.example.ui.theme.RetumberoTheme
import com.example.ui.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MusicViewModel by viewModels {
        MusicViewModel.Factory((application as RetumberoApp).container)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            val settings by viewModel.appSettings.collectAsStateWithLifecycle()
            RetumberoTheme(
                themeOption = settings.theme,
                accentOption = settings.accent,
            ) {
                RetumberoRoot(viewModel = viewModel)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val result = super.onKeyDown(keyCode, event)
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            viewModel.syncSystemVolume()
        }
        return result
    }
}

@Composable
private fun RetumberoRoot(viewModel: MusicViewModel) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    fun checkAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
    }

    var hasAudioPermission by remember { mutableStateOf(checkAudioPermission()) }
    var deniedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { results ->
            val granted = results[audioPermission] == true || checkAudioPermission()
            hasAudioPermission = granted
            if (!granted) deniedOnce = true
            viewModel.onPermissionUpdated(granted)
        },
    )

    LaunchedEffect(Unit) {
        val initial = checkAudioPermission()
        hasAudioPermission = initial
        viewModel.onPermissionUpdated(initial)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val current = checkAudioPermission()
        if (current != hasAudioPermission) {
            hasAudioPermission = current
            viewModel.onPermissionUpdated(current)
        }
        viewModel.syncSystemVolume()
    }

    if (!hasAudioPermission) {
        val showSettingsBtn = deniedOnce && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPermission)

        PermissionScreen(
            showSettingsFallback = showSettingsBtn,
            onRequestPermission = {
                val perms = buildList {
                    add(audioPermission)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }.toTypedArray()
                permissionLauncher.launch(perms)
            },
            onOpenSystemSettings = {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
                context.startActivity(intent)
            },
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val currentBottomTab = when {
        destination?.hasRoute<RetumberoRoute.Equalizer>() == true -> BottomNavTab.EQUALIZER
        destination?.hasRoute<RetumberoRoute.Effects>() == true -> BottomNavTab.EFFECTS
        destination?.hasRoute<RetumberoRoute.Library>() == true -> BottomNavTab.LIBRARY
        destination?.hasRoute<RetumberoRoute.Home>() == true -> BottomNavTab.HOME
        else -> null
    }

    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val homeTracks by viewModel.homeVisibleTracks.collectAsStateWithLifecycle()
    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val filteredLibraryTracks by viewModel.filteredLibraryTracks.collectAsStateWithLifecycle()
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val eqState by viewModel.equalizerState.collectAsStateWithLifecycle()
    val fxState by viewModel.soundEffectsState.collectAsStateWithLifecycle()
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val sourceMode by viewModel.sourceMode.collectAsStateWithLifecycle()
    val stereoFlash by viewModel.stereoStatusFlash.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val spectrumBars by viewModel.spectrumBars.collectAsStateWithLifecycle()
    val currentLyrics by viewModel.currentLyrics.collectAsStateWithLifecycle()
    val audioSessionId by viewModel.audioSessionIdFlow.collectAsStateWithLifecycle()
    val partyVisualizerFrame by viewModel.partyVisualizerFrame.collectAsStateWithLifecycle()
    val partyBassLights by viewModel.partyBassLights.collectAsStateWithLifecycle()
    val partySensitivity by viewModel.partySensitivity.collectAsStateWithLifecycle()
    val speakerFreqHz by viewModel.speakerFreqHz.collectAsStateWithLifecycle()
    val speakerChannelMode by viewModel.speakerChannelMode.collectAsStateWithLifecycle()
    val speakerTestPlaying by viewModel.speakerTestPlaying.collectAsStateWithLifecycle()
    val speakerTestDb by viewModel.speakerTestDb.collectAsStateWithLifecycle()
    val ringtonePreviewPlaying by viewModel.ringtonePreviewPlaying.collectAsStateWithLifecycle()

    fun navigateTopLevel(route: RetumberoRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentBottomTab != null) {
                RetumberoBottomBar(
                    currentTab = currentBottomTab,
                    onTabSelected = { route -> navigateTopLevel(route) },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = RetumberoRoute.Home,
            ) {
                composable<RetumberoRoute.Home> {
                    HomeScreen(
                        playbackState = playbackState,
                        tracks = homeTracks,
                        equalizerState = eqState,
                        effectsState = fxState,
                        sourceMode = sourceMode,
                        stereoFlash = stereoFlash,
                        isScanning = isScanning,
                        onVolumeChange = viewModel::setCarVolume,
                        onBassClick = viewModel::toggleBassFromStereo,
                        onEqClick = viewModel::cycleEqPresetFromStereo,
                        onOpenLocalAudioFile = viewModel::openExternalAudioUri,
                        onSrcClick = viewModel::cycleSourceModeFromStereo,
                        onPlayPauseClick = viewModel::togglePlayPause,
                        onPreviousClick = viewModel::previousTrack,
                        onNextClick = viewModel::nextTrack,
                        onSeekTo = viewModel::seekTo,
                        onTrackClick = { track ->
                            viewModel.playTrack(track, homeTracks)
                        },
                        onOpenPlayer = { navController.navigate(RetumberoRoute.Player) },
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                        onOpenCarMode = { navController.navigate(RetumberoRoute.CarMode) },
                        onOpenPartyMode = { navController.navigate(RetumberoRoute.PartyMode) },
                        onOpenSpeakerTest = { navController.navigate(RetumberoRoute.SpeakerTest) },
                        onOpenRingtoneMaker = {
                            navController.navigate(
                                RetumberoRoute.RingtoneMaker(playbackState.currentTrack?.id)
                            )
                        },
                        onRescanClick = viewModel::rescanLibrary,
                    )
                }

                composable<RetumberoRoute.Player> {
                    val isFav = playbackState.currentTrack?.id?.let { it in favoriteIds } ?: false
                    PlayerScreen(
                        playbackState = playbackState,
                        spectrumBars = spectrumBars,
                        isFavorite = isFav,
                        showLyricsSetting = settings.showLyrics,
                        currentLyrics = currentLyrics,
                        playlists = playlists,
                        onBack = { navController.popBackStack() },
                        onPlayPauseClick = viewModel::togglePlayPause,
                        onPreviousClick = viewModel::previousTrack,
                        onNextClick = viewModel::nextTrack,
                        onSeekTo = viewModel::seekTo,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleFavorite = {
                            playbackState.currentTrack?.let { viewModel.toggleFavorite(it.id) }
                        },
                        onAddToPlaylist = viewModel::addTrackToPlaylist,
                        onNavigateHome = { navigateTopLevel(RetumberoRoute.Home) },
                        onNavigateSearch = { navigateTopLevel(RetumberoRoute.Library(focusSearch = true)) },
                        onNavigateLibrary = { navigateTopLevel(RetumberoRoute.Library()) },
                        onNavigateEqualizer = { navigateTopLevel(RetumberoRoute.Equalizer) },
                        onNavigateEffects = { navigateTopLevel(RetumberoRoute.Effects) },
                        onNavigatePartyMode = { navController.navigate(RetumberoRoute.PartyMode) },
                        onNavigateRingtoneMaker = { tid ->
                            navController.navigate(RetumberoRoute.RingtoneMaker(tid))
                        },
                        onNavigateCarMode = { navController.navigate(RetumberoRoute.CarMode) },
                        onNavigateSettings = { navController.navigate(RetumberoRoute.Settings) },
                    )
                }

                composable<RetumberoRoute.Equalizer> {
                    EqualizerScreen(
                        eqState = eqState,
                        eqAlwaysActive = settings.eqAlwaysActive,
                        onToggleEnabled = viewModel::toggleEqualizerEnabled,
                        onSelectPreset = viewModel::selectEqPreset,
                        onBandChange = viewModel::updateEqBand,
                        onBassBoostChange = viewModel::setEqBassBoostKnob,
                        onVirtualizerChange = viewModel::setEqVirtualizerKnob,
                    )
                }

                composable<RetumberoRoute.Effects> {
                    EffectsScreen(
                        fxState = fxState,
                        onToggleRetumbe = viewModel::toggleRetumbeMode,
                        onToggleBass = viewModel::toggleBassEffect,
                        onBassPercentChange = viewModel::setBassEffectPercent,
                        onToggleSurround = viewModel::toggleSurroundEffect,
                        onSurroundPercentChange = viewModel::setSurroundPercent,
                        onToggleReverb = viewModel::toggleReverbEffect,
                        onReverbPercentChange = viewModel::setReverbPercent,
                        onSelectReverbType = viewModel::setReverbType,
                        onToggleVolumeAmp = viewModel::toggleVolumeAmp,
                        onVolumeAmpPercentChange = viewModel::setVolumeAmpPercent,
                        onToggleNightCompressor = viewModel::toggleNightCompressor,
                        onBalanceChange = viewModel::setBalance,
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                    )
                }

                composable<RetumberoRoute.Library> { entry ->
                    val args = entry.toRoute<RetumberoRoute.Library>()
                    LibraryScreen(
                        focusSearchOnStart = args.focusSearch,
                        searchQuery = searchQuery,
                        tracks = filteredLibraryTracks,
                        allTracks = allTracks,
                        albums = albums,
                        artists = artists,
                        playlists = playlists,
                        favoriteIds = favoriteIds,
                        playbackState = playbackState,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onPlayTrack = viewModel::playTrack,
                        onPlayNextInQueue = viewModel::playNextInQueue,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onCreatePlaylist = viewModel::createPlaylist,
                        onAddTrackToPlaylist = viewModel::addTrackToPlaylist,
                        onRemoveTrackFromPlaylist = viewModel::removeTrackFromPlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onPlayPauseClick = viewModel::togglePlayPause,
                        onOpenPlayer = { navController.navigate(RetumberoRoute.Player) },
                        onOpenEqualizer = { navigateTopLevel(RetumberoRoute.Equalizer) },
                        onOpenPartyMode = { navController.navigate(RetumberoRoute.PartyMode) },
                        onOpenSpeakerTest = { navController.navigate(RetumberoRoute.SpeakerTest) },
                        onOpenRingtoneMaker = { tid ->
                            navController.navigate(RetumberoRoute.RingtoneMaker(tid))
                        },
                        onOpenCarMode = { navController.navigate(RetumberoRoute.CarMode) },
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                        onRescanLibrary = viewModel::rescanLibrary,
                    )
                }

                composable<RetumberoRoute.Settings> {
                    SettingsScreen(
                        settings = settings,
                        sleepRemainingSec = playbackState.sleepTimerRemainingSec,
                        onBack = { navController.popBackStack() },
                        onSelectTheme = viewModel::setThemeOption,
                        onSelectAccent = viewModel::setAccentOption,
                        onToggleEqAlwaysActive = viewModel::setEqAlwaysActive,
                        onToggleGapless = viewModel::setGaplessPlayback,
                        onSelectCrossfade = viewModel::setCrossfadeSeconds,
                        onSelectSleepTimer = viewModel::setSleepTimer,
                        onToggleShowLyrics = viewModel::setShowLyrics,
                        onToggleHighQuality = viewModel::setHighAudioQuality,
                        onSelectSortOrder = viewModel::setSortOption,
                        onToggleNotifications = viewModel::setPlaybackNotifications,
                    )
                }

                composable<RetumberoRoute.PartyMode> {
                    PartyModeScreen(
                        playbackState = playbackState,
                        audioSessionId = audioSessionId,
                        visualizerFrame = partyVisualizerFrame,
                        pcmSpectrumBars = spectrumBars,
                        bassLightsEnabled = partyBassLights,
                        sensitivity = partySensitivity,
                        onStartVisualizer = viewModel::startPartyVisualizer,
                        onStopVisualizer = viewModel::stopPartyVisualizer,
                        onBassLightsChange = viewModel::setPartyBassLights,
                        onSensitivityChange = viewModel::setPartySensitivity,
                        onPlayPauseClick = viewModel::togglePlayPause,
                        onBack = { navController.popBackStack() },
                        onOpenCarMode = { navController.navigate(RetumberoRoute.CarMode) },
                        onOpenSpeakerTest = { navController.navigate(RetumberoRoute.SpeakerTest) },
                        onOpenRingtoneMaker = {
                            navController.navigate(
                                RetumberoRoute.RingtoneMaker(playbackState.currentTrack?.id)
                            )
                        },
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                    )
                }

                composable<RetumberoRoute.SpeakerTest> {
                    SpeakerTestScreen(
                        frequencyHz = speakerFreqHz,
                        channelMode = speakerChannelMode,
                        isPlaying = speakerTestPlaying,
                        outputLevelDb = speakerTestDb,
                        onFrequencyChange = viewModel::setSpeakerFrequency,
                        onQuickFrequencyClick = viewModel::selectQuickSpeakerFrequency,
                        onToggleTone = viewModel::toggleSpeakerTest,
                        onSelectChannel = viewModel::toggleSpeakerChannel,
                        onStopTone = viewModel::stopSpeakerTest,
                        onBack = { navController.popBackStack() },
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                        onOpenPartyMode = { navController.navigate(RetumberoRoute.PartyMode) },
                        onOpenRingtoneMaker = {
                            navController.navigate(
                                RetumberoRoute.RingtoneMaker(playbackState.currentTrack?.id)
                            )
                        },
                    )
                }

                composable<RetumberoRoute.RingtoneMaker> { entry ->
                    val args = entry.toRoute<RetumberoRoute.RingtoneMaker>()
                    val initialTrack = remember(args.trackId, allTracks, playbackState.currentTrack) {
                        args.trackId?.let { id -> allTracks.firstOrNull { it.id == id } }
                            ?: playbackState.currentTrack
                            ?: allTracks.firstOrNull()
                    }
                    RingtoneMakerScreen(
                        allTracks = allTracks,
                        initialTrack = initialTrack,
                        isPreviewPlaying = ringtonePreviewPlaying,
                        onExtractWaveform = viewModel::extractWaveformForTrack,
                        onTogglePreview = viewModel::toggleRingtonePreview,
                        onStopPreview = viewModel::stopRingtonePreview,
                        onSaveTone = viewModel::saveRingtone,
                        onBack = { navController.popBackStack() },
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                    )
                }

                composable<RetumberoRoute.CarMode> {
                    CarModeScreen(
                        playbackState = playbackState,
                        retumbeActive = fxState.retumbeMode,
                        onPlayPauseClick = viewModel::togglePlayPause,
                        onPreviousClick = viewModel::previousTrack,
                        onNextClick = viewModel::nextTrack,
                        onSeekTo = viewModel::seekTo,
                        onToggleRetumbe = viewModel::toggleRetumbeMode,
                        onOpenEqualizer = { navigateTopLevel(RetumberoRoute.Equalizer) },
                        onOpenPartyMode = { navController.navigate(RetumberoRoute.PartyMode) },
                        onOpenSpeakerTest = { navController.navigate(RetumberoRoute.SpeakerTest) },
                        onOpenSettings = { navController.navigate(RetumberoRoute.Settings) },
                        onExitCarMode = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
