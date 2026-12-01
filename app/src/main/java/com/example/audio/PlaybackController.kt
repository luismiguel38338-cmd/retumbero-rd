package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.MediaStoreRepository
import com.example.model.RepeatModeState
import com.example.model.Track
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.pow

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val volumeFraction: Float = 0.72f,
    val sleepTimerRemainingSec: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val pitchSemitones: Int = 0,
)

class PlaybackController(
    private val context: Context,
    private val audioProcessor: RetumberoAudioProcessor,
    private val mediaStoreRepository: MediaStoreRepository,
    private val gaplessPlaybackFlow: MutableStateFlow<Boolean>,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    private var activeTracks: List<Track> = emptyList()
    private var crossfadeSeconds: Int = 6
    private var gaplessEnabled: Boolean = true
    private var safeVolumeLimitPct: Int = 90
    private var lastLoadedArtTrackId: Long? = null

    private var speedVal: Float = 1.0f
    private var pitchSemi: Int = 0

    var onTrackStartedCallback: ((Track) -> Unit)? = null
    var onSaveResumeCallback: ((Track, Long, Long) -> Unit)? = null

    private val _state = MutableStateFlow(
        PlaybackUiState(volumeFraction = readSystemVolumeFraction())
    )
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startProgressLoop()
            } else {
                audioProcessor.clearSpectrum()
                _state.value.currentTrack?.let { tr ->
                    val pos = mediaController?.currentPosition?.coerceAtLeast(0L) ?: _state.value.positionMs
                    val dur = mediaController?.duration?.takeIf { d -> d > 0L } ?: _state.value.durationMs
                    onSaveResumeCallback?.invoke(tr, pos, dur)
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncCurrentTrackFromPlayer()
            refreshArtworkForNotification()
            _state.value.currentTrack?.let { onTrackStartedCallback?.invoke(it) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncCurrentTrackFromPlayer()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _state.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            val mapped = when (repeatMode) {
                Player.REPEAT_MODE_ALL -> RepeatModeState.ALL
                Player.REPEAT_MODE_ONE -> RepeatModeState.ONE
                else -> RepeatModeState.OFF
            }
            _state.update { it.copy(repeatMode = mapped) }
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(
            context,
            ComponentName(context, RetumberoPlaybackService::class.java),
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(playerListener)
                    applySpeedAndPitchToPlayer(controller)
                    syncCurrentTrackFromPlayer()
                    if (controller.isPlaying) {
                        startProgressLoop()
                    }
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    fun updatePlaybackSettings(
        crossfadeSec: Int,
        gapless: Boolean,
        safeVolumeLimitPercent: Int,
        speed: Float,
        pitchSemitones: Int,
    ) {
        crossfadeSeconds = crossfadeSec.coerceIn(0, 12)
        gaplessEnabled = gapless
        safeVolumeLimitPct = safeVolumeLimitPercent.coerceIn(50, 100)
        gaplessPlaybackFlow.value = gapless
        speedVal = speed.coerceIn(0.5f, 2.0f)
        pitchSemi = pitchSemitones.coerceIn(-6, 6)
        _state.update { it.copy(playbackSpeed = speedVal, pitchSemitones = pitchSemi) }
        mediaController?.let { applySpeedAndPitchToPlayer(it) }
    }

    fun setSpeedAndPitch(speed: Float, semitones: Int) {
        speedVal = speed.coerceIn(0.5f, 2.0f)
        pitchSemi = semitones.coerceIn(-6, 6)
        _state.update { it.copy(playbackSpeed = speedVal, pitchSemitones = pitchSemi) }
        mediaController?.let { applySpeedAndPitchToPlayer(it) }
    }

    private fun applySpeedAndPitchToPlayer(controller: MediaController) {
        val pitchFactor = 2.0.pow(pitchSemi / 12.0).toFloat().coerceIn(0.5f, 2.0f)
        runCatching {
            controller.playbackParameters = PlaybackParameters(speedVal, pitchFactor)
        }
    }

    fun setQueueIfEmpty(tracks: List<Track>, preferredTrackId: Long?) {
        if (tracks.isEmpty()) return
        val controller = mediaController
        if (controller != null && controller.mediaItemCount > 0) {
            activeTracks = tracks
            return
        }
        activeTracks = tracks
        val startIndex = preferredTrackId?.let { id ->
            tracks.indexOfFirst { it.id == id }.takeIf { it >= 0 }
        } ?: 0

        if (controller != null) {
            val items = tracks.map { it.toMediaItem(null) }
            controller.setMediaItems(items, startIndex, 0L)
            controller.prepare()
            _state.update {
                it.copy(
                    currentTrack = tracks[startIndex],
                    queue = tracks,
                    currentIndex = startIndex,
                    durationMs = tracks[startIndex].durationMs,
                )
            }
            refreshArtworkForNotification()
        } else {
            _state.update {
                it.copy(
                    currentTrack = tracks[startIndex],
                    queue = tracks,
                    currentIndex = startIndex,
                    durationMs = tracks[startIndex].durationMs,
                )
            }
        }
    }

    fun refreshTracksMetadata(updatedTracks: List<Track>) {
        activeTracks = updatedTracks
        val current = _state.value.currentTrack ?: return
        val fresh = updatedTracks.firstOrNull { it.id == current.id } ?: return
        _state.update { it.copy(currentTrack = fresh, queue = updatedTracks) }
        lastLoadedArtTrackId = null
        refreshArtworkForNotification()
    }

    fun playTrackList(tracks: List<Track>, startIndex: Int, startPositionMs: Long = 0L) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        activeTracks = tracks

        val controller = mediaController
        if (controller == null) {
            connect()
            _state.update {
                it.copy(
                    currentTrack = tracks[safeIndex],
                    queue = tracks,
                    currentIndex = safeIndex,
                    durationMs = tracks[safeIndex].durationMs,
                )
            }
            return
        }

        val items = tracks.map { it.toMediaItem(null) }
        controller.setMediaItems(items, safeIndex, startPositionMs.coerceAtLeast(0L))
        controller.prepare()
        applySpeedAndPitchToPlayer(controller)
        controller.play()
        audioProcessor.setFadeGain(1f)
        _state.update {
            it.copy(
                currentTrack = tracks[safeIndex],
                queue = tracks,
                currentIndex = safeIndex,
                durationMs = tracks[safeIndex].durationMs,
                positionMs = startPositionMs.coerceAtLeast(0L),
                isPlaying = true,
            )
        }
        onTrackStartedCallback?.invoke(tracks[safeIndex])
        refreshArtworkForNotification()
    }

    fun playSingleExternalTrack(track: Track) {
        val merged = listOf(track) + activeTracks.filter { it.id != track.id }
        playTrackList(merged, 0)
    }

    fun playNextInQueue(track: Track) {
        val controller = mediaController ?: return
        if (activeTracks.isEmpty()) {
            playTrackList(listOf(track), 0)
            return
        }
        val insertIndex = (controller.currentMediaItemIndex + 1).coerceAtMost(controller.mediaItemCount)
        val mutable = activeTracks.toMutableList()
        mutable.add(insertIndex.coerceAtMost(mutable.size), track)
        activeTracks = mutable
        controller.addMediaItem(insertIndex, track.toMediaItem(null))
        _state.update { it.copy(queue = activeTracks) }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: run {
            connect()
            return
        }
        if (controller.mediaItemCount == 0 && activeTracks.isNotEmpty()) {
            playTrackList(activeTracks, _state.value.currentIndex.coerceAtLeast(0))
            return
        }
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_IDLE) {
                controller.prepare()
            }
            controller.play()
        }
    }

    fun pauseIfPlaying() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        }
    }

    fun next() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            if (!controller.isPlaying) controller.play()
        } else if (activeTracks.isNotEmpty()) {
            playTrackList(activeTracks, 0)
        }
    }

    fun previous() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3500L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
            if (!controller.isPlaying) controller.play()
        } else if (activeTracks.isNotEmpty()) {
            playTrackList(activeTracks, activeTracks.lastIndex)
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        controller.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun setVolumeFraction(fraction: Float) {
        val ceiling = (safeVolumeLimitPct / 100f).coerceIn(0.5f, 1f)
        val clamped = fraction.coerceIn(0f, ceiling)
        _state.update { it.copy(volumeFraction = clamped) }
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val targetStep = (clamped * maxVol).toInt().coerceIn(0, maxVol)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
        }
    }

    fun syncVolumeFromSystem() {
        _state.update { it.copy(volumeFraction = readSystemVolumeFraction()) }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0) }
            audioProcessor.setFadeGain(1f)
            return
        }
        val totalSeconds = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = totalSeconds) }
        sleepTimerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
                if (remaining in 1..3) {
                    audioProcessor.setFadeGain(remaining / 3f)
                }
            }
            if (isActive) {
                mediaController?.pause()
                audioProcessor.setFadeGain(1f)
                _state.update { it.copy(sleepTimerRemainingSec = 0) }
            }
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tickCount = 0
            while (isActive) {
                val controller = mediaController
                if (controller != null) {
                    val pos = controller.currentPosition.coerceAtLeast(0L)
                    val dur = controller.duration.takeIf { it > 0L }
                        ?: _state.value.currentTrack?.durationMs
                        ?: 0L

                    val cfMs = crossfadeSeconds * 1000L
                    if (cfMs > 0L && dur > cfMs * 2L && controller.isPlaying) {
                        val fadeGain = when {
                            pos < cfMs -> (pos.toFloat() / cfMs.toFloat()).coerceIn(0.15f, 1f)
                            dur - pos < cfMs -> ((dur - pos).toFloat() / cfMs.toFloat()).coerceIn(0.15f, 1f)
                            else -> 1f
                        }
                        audioProcessor.setFadeGain(fadeGain)
                    } else {
                        audioProcessor.setFadeGain(1f)
                    }

                    _state.update {
                        it.copy(
                            positionMs = pos,
                            durationMs = dur,
                            isPlaying = controller.isPlaying,
                            volumeFraction = readSystemVolumeFraction(),
                        )
                    }

                    tickCount++
                    if (tickCount % 25 == 0) {
                        _state.value.currentTrack?.let { tr ->
                            onSaveResumeCallback?.invoke(tr, pos, dur)
                        }
                    }

                    if (!controller.isPlaying) break
                } else {
                    break
                }
                delay(200L)
            }
        }
    }

    private fun syncCurrentTrackFromPlayer() {
        val controller = mediaController ?: return
        val index = controller.currentMediaItemIndex
        val mediaId = controller.currentMediaItem?.mediaId?.toLongOrNull()
        val track = activeTracks.firstOrNull { it.id == mediaId }
            ?: activeTracks.getOrNull(index)
            ?: _state.value.currentTrack
        val dur = controller.duration.takeIf { it > 0L } ?: track?.durationMs ?: 0L
        _state.update {
            it.copy(
                currentTrack = track,
                currentIndex = if (index >= 0) index else it.currentIndex,
                durationMs = dur,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                isPlaying = controller.isPlaying,
            )
        }
    }

    private fun refreshArtworkForNotification() {
        val controller = mediaController ?: return
        val track = _state.value.currentTrack ?: return
        if (lastLoadedArtTrackId == track.id) return
        lastLoadedArtTrackId = track.id

        scope.launch {
            val artBytes = mediaStoreRepository.extractArtworkBytes(track)
            val idx = controller.currentMediaItemIndex
            val item = controller.currentMediaItem
            if (idx >= 0 && item != null && item.mediaId == track.id.toString() && artBytes != null) {
                val updated = track.toMediaItem(artBytes)
                controller.replaceMediaItem(idx, updated)
            }
        }
    }

    private fun readSystemVolumeFraction(): Float {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curr = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (curr.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)
    }

    private fun Track.toMediaItem(artworkBytes: ByteArray?): MediaItem {
        val metaBuilder = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
        if (artworkBytes != null) {
            metaBuilder.setArtworkData(artworkBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
        } else if (albumArtUri != null && albumArtUri.scheme != "file") {
            metaBuilder.setArtworkUri(albumArtUri)
        }
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(metaBuilder.build())
            .build()
    }
}
