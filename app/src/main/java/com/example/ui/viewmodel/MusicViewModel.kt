package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.PlaybackUiState
import com.example.model.AccentColorOption
import com.example.model.Album
import com.example.model.AppSettings
import com.example.model.AppThemeOption
import com.example.model.Artist
import com.example.model.EQ_MAX_DB
import com.example.model.EQ_MIN_DB
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.ReverbType
import com.example.model.SortOption
import com.example.model.SoundEffectsState
import com.example.model.StereoSourceMode
import com.example.model.Track
import com.example.model.UserPlaylist
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class MusicViewModel(private val container: AppContainer) : ViewModel() {

    private val mediaStore = container.mediaStoreRepository
    private val prefs = container.preferencesRepository
    private val playback = container.playbackController
    private val effectsManager = container.audioEffectsManager
    private val audioProcessor = container.audioProcessor

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _allTracks = MutableStateFlow<List<Track>>(emptyList())
    val allTracks: StateFlow<List<Track>> = _allTracks.asStateFlow()

    private val _albums = MutableStateFlow<List<Album>>(emptyList())
    val albums: StateFlow<List<Album>> = _albums.asStateFlow()

    private val _artists = MutableStateFlow<List<Artist>>(emptyList())
    val artists: StateFlow<List<Artist>> = _artists.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sourceMode = MutableStateFlow(StereoSourceMode.PHONE_MP3)
    val sourceMode: StateFlow<StereoSourceMode> = _sourceMode.asStateFlow()

    private val _stereoStatusFlash = MutableStateFlow<String?>(null)
    val stereoStatusFlash: StateFlow<String?> = _stereoStatusFlash.asStateFlow()

    private val _currentLyrics = MutableStateFlow<String?>(null)
    val currentLyrics: StateFlow<String?> = _currentLyrics.asStateFlow()

    private val _eqState = MutableStateFlow(EqualizerState())
    val equalizerState: StateFlow<EqualizerState> = _eqState.asStateFlow()

    private val _fxState = MutableStateFlow(SoundEffectsState())
    val soundEffectsState: StateFlow<SoundEffectsState> = _fxState.asStateFlow()

    private val _settings = MutableStateFlow(AppSettings())
    val appSettings: StateFlow<AppSettings> = _settings.asStateFlow()

    val favoriteIds: StateFlow<Set<Long>> = prefs.favoriteIdsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val playlists: StateFlow<List<UserPlaylist>> = prefs.playlistsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val playbackState: StateFlow<PlaybackUiState> = playback.state
    val spectrumBars: StateFlow<FloatArray> = audioProcessor.spectrumFlow

    val homeVisibleTracks: StateFlow<List<Track>> = combine(
        _allTracks,
        _sourceMode,
        favoriteIds,
    ) { tracks, mode, favs ->
        when (mode) {
            StereoSourceMode.PHONE_MP3 -> tracks
            StereoSourceMode.PHONE_ALL -> tracks
            StereoSourceMode.FAVORITES_MIX -> tracks.filter { it.id in favs }.ifEmpty { tracks }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val filteredLibraryTracks: StateFlow<List<Track>> = combine(
        _allTracks,
        _searchQuery,
    ) { tracks, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            tracks
        } else {
            tracks.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private var flashJob: Job? = null
    private var preRetumbeFxSnapshot: SoundEffectsState? = null
    private var preRetumbeEqSnapshot: EqualizerState? = null

    init {
        playback.connect()

        viewModelScope.launch {
            _eqState.value = prefs.equalizerStateFlow.first()
            _fxState.value = prefs.soundEffectsFlow.first()
            _settings.value = prefs.settingsFlow.first()
            syncDspAndPlayback()
        }

        // Persist last playing track ID & fetch embedded lyrics when track changes
        viewModelScope.launch {
            var lastId: Long? = null
            playbackState.collect { st ->
                val track = st.currentTrack
                if (track != null && track.id != lastId) {
                    lastId = track.id
                    prefs.saveLastTrackId(track.id)
                    _currentLyrics.value = mediaStore.extractLyrics(track)
                }
            }
        }
    }

    fun onPermissionUpdated(granted: Boolean) {
        _hasPermission.value = granted
        if (granted) {
            rescanLibrary()
        }
    }

    fun rescanLibrary() {
        viewModelScope.launch {
            _isScanning.value = true
            val sort = _settings.value.sortOption
            val loaded = mediaStore.loadLocalTracks(sort)
            _allTracks.value = loaded
            _albums.value = mediaStore.groupAlbums(loaded)
            _artists.value = mediaStore.groupArtists(loaded)
            val lastTrackId = prefs.lastTrackIdFlow.first()
            playback.setQueueIfEmpty(loaded, lastTrackId)
            _isScanning.value = false
        }
    }

    fun openExternalAudioUri(uri: Uri) {
        viewModelScope.launch {
            val track = mediaStore.loadTrackFromUri(uri)
            if (track != null) {
                flashStereoMessage("USB / ARCHIVO: ${track.formatLabel}")
                playback.playSingleExternalTrack(track)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun playTrack(track: Track, list: List<Track> = homeVisibleTracks.value) {
        val targetList = list.ifEmpty { _allTracks.value }
        val index = targetList.indexOfFirst { it.id == track.id }.takeIf { it >= 0 } ?: 0
        playback.playTrackList(targetList, index)
    }

    fun playTracksFromStart(list: List<Track>) {
        if (list.isNotEmpty()) {
            playback.playTrackList(list, 0)
        }
    }

    fun playNextInQueue(track: Track) {
        playback.playNextInQueue(track)
    }

    fun togglePlayPause() = playback.togglePlayPause()
    fun nextTrack() = playback.next()
    fun previousTrack() = playback.previous()
    fun seekTo(ms: Long) = playback.seekTo(ms)
    fun toggleShuffle() = playback.toggleShuffle()
    fun cycleRepeatMode() = playback.cycleRepeatMode()

    fun setCarVolume(fraction: Float) {
        playback.setVolumeFraction(fraction)
        val pct = (fraction.coerceIn(0f, 1f) * 100).toInt()
        flashStereoMessage("VOLUMEN: $pct%")
    }

    fun syncSystemVolume() {
        playback.syncVolumeFromSystem()
    }

    // --- Car Stereo Hardware Buttons ---

    fun toggleBassFromStereo() {
        val current = _fxState.value
        val nextEnabled = !current.bassBoostEnabled
        val nextPct = if (nextEnabled && current.bassBoostPercent < 30) 75 else current.bassBoostPercent
        updateEffects(current.copy(bassBoostEnabled = nextEnabled, bassBoostPercent = nextPct))
        flashStereoMessage(if (nextEnabled) "BASS BOOST: ON ($nextPct%)" else "BASS BOOST: OFF")
    }

    fun cycleEqPresetFromStereo() {
        val presets = EqPreset.entries
        val currentIdx = presets.indexOf(_eqState.value.preset)
        val nextPreset = presets[(currentIdx + 1) % presets.size]
        selectEqPreset(nextPreset)
        flashStereoMessage("EQ: ${nextPreset.label.uppercase()}")
    }

    fun cycleSourceModeFromStereo() {
        val modes = StereoSourceMode.entries
        val next = modes[(modes.indexOf(_sourceMode.value) + 1) % modes.size]
        _sourceMode.value = next
        flashStereoMessage(next.displayLabel)
    }

    fun flashStereoMessage(message: String) {
        flashJob?.cancel()
        _stereoStatusFlash.value = message
        flashJob = viewModelScope.launch {
            delay(2100L)
            _stereoStatusFlash.value = null
        }
    }

    // --- Equalizer Controls ---

    fun toggleEqualizerEnabled() {
        val current = _eqState.value
        val nextEnabled = if (_settings.value.eqAlwaysActive) true else !current.enabled
        updateEqualizer(current.copy(enabled = nextEnabled))
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        updateEqualizer(_eqState.value.copy(enabled = enabled))
    }

    fun selectEqPreset(preset: EqPreset) {
        val current = _eqState.value
        updateEqualizer(
            current.copy(
                enabled = true,
                preset = preset,
                bandGainsDb = preset.gainsDb.toList(),
            )
        )
    }

    fun updateEqBand(index: Int, gainDb: Float) {
        val current = _eqState.value
        val clamped = gainDb.coerceIn(EQ_MIN_DB, EQ_MAX_DB)
        val updatedBands = current.bandGainsDb.toMutableList()
        if (index in updatedBands.indices) {
            updatedBands[index] = clamped
            updateEqualizer(
                current.copy(
                    enabled = true,
                    preset = EqPreset.CUSTOM,
                    bandGainsDb = updatedBands,
                )
            )
        }
    }

    fun setEqBassBoostKnob(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        updateEqualizer(_eqState.value.copy(bassBoostPercent = clamped))
        updateEffects(_fxState.value.copy(bassBoostEnabled = clamped > 0, bassBoostPercent = clamped))
    }

    fun setEqVirtualizerKnob(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        updateEqualizer(_eqState.value.copy(virtualizerPercent = clamped))
        updateEffects(_fxState.value.copy(surroundEnabled = clamped > 0, surroundPercent = clamped))
    }

    // --- Sound Effects Controls ---

    fun toggleRetumbeMode() {
        val fx = _fxState.value
        val eq = _eqState.value
        if (!fx.retumbeMode) {
            preRetumbeFxSnapshot = fx
            preRetumbeEqSnapshot = eq
            updateEffects(
                fx.copy(
                    retumbeMode = true,
                    bassBoostEnabled = true,
                    bassBoostPercent = 95,
                    volumeAmpEnabled = true,
                    volumeAmpPercent = 85,
                )
            )
            updateEqualizer(
                eq.copy(
                    enabled = true,
                    preset = EqPreset.HEAVY_BASS,
                    bandGainsDb = EqPreset.HEAVY_BASS.gainsDb,
                    bassBoostPercent = 95,
                )
            )
            flashStereoMessage("MODO RETUMBE: ACTIVADO")
        } else {
            val restoredFx = (preRetumbeFxSnapshot ?: fx).copy(retumbeMode = false)
            val restoredEq = preRetumbeEqSnapshot ?: eq
            updateEffects(restoredFx)
            updateEqualizer(restoredEq)
            flashStereoMessage("MODO RETUMBE: APAGADO")
        }
    }

    fun toggleBassEffect() {
        val fx = _fxState.value
        updateEffects(fx.copy(bassBoostEnabled = !fx.bassBoostEnabled))
    }

    fun setBassEffectPercent(percent: Int) {
        val p = percent.coerceIn(0, 100)
        updateEffects(_fxState.value.copy(bassBoostEnabled = p > 0, bassBoostPercent = p))
        updateEqualizer(_eqState.value.copy(bassBoostPercent = p))
    }

    fun toggleSurroundEffect() {
        val fx = _fxState.value
        updateEffects(fx.copy(surroundEnabled = !fx.surroundEnabled))
    }

    fun setSurroundPercent(percent: Int) {
        val p = percent.coerceIn(0, 100)
        updateEffects(_fxState.value.copy(surroundEnabled = p > 0, surroundPercent = p))
        updateEqualizer(_eqState.value.copy(virtualizerPercent = p))
    }

    fun toggleReverbEffect() {
        val fx = _fxState.value
        updateEffects(fx.copy(reverbEnabled = !fx.reverbEnabled))
    }

    fun setReverbPercent(percent: Int) {
        val p = percent.coerceIn(0, 100)
        updateEffects(_fxState.value.copy(reverbEnabled = p > 0, reverbPercent = p))
    }

    fun setReverbType(type: ReverbType) {
        updateEffects(_fxState.value.copy(reverbEnabled = true, reverbType = type))
    }

    fun toggleVolumeAmp() {
        val fx = _fxState.value
        updateEffects(fx.copy(volumeAmpEnabled = !fx.volumeAmpEnabled))
    }

    fun setVolumeAmpPercent(percent: Int) {
        val p = percent.coerceIn(0, 100)
        updateEffects(_fxState.value.copy(volumeAmpEnabled = p > 0, volumeAmpPercent = p))
    }

    fun toggleNightCompressor() {
        val fx = _fxState.value
        updateEffects(fx.copy(nightCompressorEnabled = !fx.nightCompressorEnabled))
    }

    fun setBalance(balance: Float) {
        val snapped = if (kotlin.math.abs(balance) < 0.05f) 0f else balance.coerceIn(-1f, 1f)
        updateEffects(_fxState.value.copy(balance = snapped))
    }

    // --- Favorites & Playlists ---

    fun toggleFavorite(trackId: Long) {
        viewModelScope.launch {
            prefs.toggleFavorite(trackId)
        }
    }

    fun createPlaylist(name: String, initialTrackId: Long? = null) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val current = playlists.value.toMutableList()
            current.add(
                UserPlaylist(
                    id = UUID.randomUUID().toString(),
                    name = clean,
                    trackIds = if (initialTrackId != null) listOf(initialTrackId) else emptyList(),
                )
            )
            prefs.savePlaylists(current)
        }
    }

    fun addTrackToPlaylist(playlistId: String, trackId: Long) {
        viewModelScope.launch {
            val updated = playlists.value.map { pl ->
                if (pl.id == playlistId && trackId !in pl.trackIds) {
                    pl.copy(trackIds = pl.trackIds + trackId)
                } else {
                    pl
                }
            }
            prefs.savePlaylists(updated)
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: Long) {
        viewModelScope.launch {
            val updated = playlists.value.map { pl ->
                if (pl.id == playlistId) {
                    pl.copy(trackIds = pl.trackIds - trackId)
                } else {
                    pl
                }
            }
            prefs.savePlaylists(updated)
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            prefs.savePlaylists(playlists.value.filterNot { it.id == playlistId })
        }
    }

    // --- Settings ---

    fun setThemeOption(theme: AppThemeOption) = updateSettings(_settings.value.copy(theme = theme))
    fun setAccentOption(accent: AccentColorOption) = updateSettings(_settings.value.copy(accent = accent))

    fun setEqAlwaysActive(alwaysActive: Boolean) {
        updateSettings(_settings.value.copy(eqAlwaysActive = alwaysActive))
        if (alwaysActive && !_eqState.value.enabled) {
            updateEqualizer(_eqState.value.copy(enabled = true))
        }
    }

    fun setGaplessPlayback(gapless: Boolean) {
        updateSettings(_settings.value.copy(gaplessPlayback = gapless))
    }

    fun setCrossfadeSeconds(seconds: Int) {
        updateSettings(_settings.value.copy(crossfadeSeconds = seconds.coerceIn(0, 12)))
    }

    fun setSleepTimer(minutes: Int) {
        updateSettings(_settings.value.copy(sleepTimerMinutes = minutes))
        playback.startSleepTimer(minutes)
    }

    fun setShowLyrics(show: Boolean) = updateSettings(_settings.value.copy(showLyrics = show))
    fun setHighAudioQuality(high: Boolean) = updateSettings(_settings.value.copy(highAudioQuality = high))

    fun setSortOption(sort: SortOption) {
        updateSettings(_settings.value.copy(sortOption = sort))
        if (_hasPermission.value) {
            rescanLibrary()
        }
    }

    fun setPlaybackNotifications(enabled: Boolean) {
        updateSettings(_settings.value.copy(playbackNotifications = enabled))
    }

    private fun updateEqualizer(next: EqualizerState) {
        _eqState.value = next
        syncDspAndPlayback()
        viewModelScope.launch { prefs.saveEqualizer(next) }
    }

    private fun updateEffects(next: SoundEffectsState) {
        _fxState.value = next
        syncDspAndPlayback()
        viewModelScope.launch { prefs.saveSoundEffects(next) }
    }

    private fun updateSettings(next: AppSettings) {
        _settings.value = next
        syncDspAndPlayback()
        viewModelScope.launch { prefs.saveSettings(next) }
    }

    val audioSessionIdFlow: StateFlow<Int> = container.audioSessionIdFlow.asStateFlow()
    val partyVisualizerFrame: StateFlow<com.example.audio.PartyVisualizerFrame> = container.visualizerMonitor.frame
    val speakerTestPlaying: StateFlow<Boolean> = container.speakerTestEngine.isPlaying
    val speakerTestDb: StateFlow<Float> = container.speakerTestEngine.outputLevelDb
    val ringtonePreviewPlaying: StateFlow<Boolean> = container.ringtoneMakerEngine.isPreviewPlaying

    private val _partyBassLights = MutableStateFlow(true)
    val partyBassLights: StateFlow<Boolean> = _partyBassLights.asStateFlow()

    private val _partySensitivity = MutableStateFlow(0.85f)
    val partySensitivity: StateFlow<Float> = _partySensitivity.asStateFlow()

    private val _speakerFreqHz = MutableStateFlow(40f)
    val speakerFreqHz: StateFlow<Float> = _speakerFreqHz.asStateFlow()

    private val _speakerChannelMode = MutableStateFlow(com.example.audio.SpeakerChannelMode.BOTH)
    val speakerChannelMode: StateFlow<com.example.audio.SpeakerChannelMode> = _speakerChannelMode.asStateFlow()

    // --- Party Mode (Modo Fiesta) ---

    fun startPartyVisualizer() {
        container.visualizerMonitor.start(container.audioSessionIdFlow.value)
    }

    fun stopPartyVisualizer() {
        container.visualizerMonitor.stop()
    }

    fun setPartyBassLights(enabled: Boolean) {
        _partyBassLights.value = enabled
    }

    fun setPartySensitivity(value: Float) {
        _partySensitivity.value = value.coerceIn(0.1f, 1.5f)
    }

    // --- Speaker Test (Prueba de Bocinas) ---

    fun setSpeakerFrequency(freqHz: Float) {
        val clamped = freqHz.coerceIn(20f, 1000f)
        _speakerFreqHz.value = clamped
        container.speakerTestEngine.setFrequency(clamped)
    }

    fun selectQuickSpeakerFrequency(freqHz: Float) {
        val clamped = freqHz.coerceIn(20f, 1000f)
        _speakerFreqHz.value = clamped
        playback.pauseIfPlaying()
        container.speakerTestEngine.start(clamped, _speakerChannelMode.value)
    }

    fun toggleSpeakerChannel(mode: com.example.audio.SpeakerChannelMode) {
        val next = if (_speakerChannelMode.value == mode) {
            com.example.audio.SpeakerChannelMode.BOTH
        } else {
            mode
        }
        _speakerChannelMode.value = next
        container.speakerTestEngine.setChannelMode(next)
        if (!speakerTestPlaying.value) {
            playback.pauseIfPlaying()
            container.speakerTestEngine.start(_speakerFreqHz.value, next)
        }
    }

    fun toggleSpeakerTest() {
        if (speakerTestPlaying.value) {
            container.speakerTestEngine.stop()
        } else {
            playback.pauseIfPlaying()
            container.speakerTestEngine.start(_speakerFreqHz.value, _speakerChannelMode.value)
        }
    }

    fun stopSpeakerTest() {
        container.speakerTestEngine.stop()
    }

    // --- Ringtone Maker (Crear Tono) ---

    suspend fun extractWaveformForTrack(track: Track): List<Float> {
        return container.ringtoneMakerEngine.extractWaveform(track.contentUri)
    }

    fun toggleRingtonePreview(track: Track, startMs: Long, endMs: Long) {
        if (!ringtonePreviewPlaying.value) {
            playback.pauseIfPlaying()
        }
        container.ringtoneMakerEngine.togglePreview(track.contentUri, startMs, endMs)
    }

    fun stopRingtonePreview() {
        container.ringtoneMakerEngine.stopPreview()
    }

    suspend fun saveRingtone(
        track: Track,
        startMs: Long,
        endMs: Long,
        action: com.example.audio.ToneSaveAction,
    ): com.example.audio.ToneSaveResult {
        container.ringtoneMakerEngine.stopPreview()
        return container.ringtoneMakerEngine.trimAndSaveTone(track, startMs, endMs, action)
    }

    override fun onCleared() {
        container.visualizerMonitor.stop()
        container.speakerTestEngine.stop()
        container.ringtoneMakerEngine.releasePreview()
        super.onCleared()
    }

    private fun syncDspAndPlayback() {
        val s = _settings.value
        effectsManager.applyStates(
            equalizer = _eqState.value,
            effects = _fxState.value,
            alwaysActive = s.eqAlwaysActive,
            highAudioQuality = s.highAudioQuality,
        )
        playback.updatePlaybackSettings(
            crossfadeSec = s.crossfadeSeconds,
            gapless = s.gaplessPlayback,
        )
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MusicViewModel(container) as T
        }
    }
}
