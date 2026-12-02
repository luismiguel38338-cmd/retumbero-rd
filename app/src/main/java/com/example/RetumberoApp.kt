package com.example

import android.app.Application
import com.example.audio.AudioConverterEngine
import com.example.audio.AudioEffectsManager
import com.example.audio.AudioRoutingMonitor
import com.example.audio.MusicAlarmScheduler
import com.example.audio.PlaybackController
import com.example.audio.ProximityGestureManager
import com.example.audio.ReplayGainAnalyzer
import com.example.audio.RetumberoAudioProcessor
import com.example.audio.RingtoneMakerEngine
import com.example.audio.RtaAndLiveMicEngine
import com.example.audio.SessionVisualizerMonitor
import com.example.audio.SongCutterEngine
import com.example.audio.SpeakerTestEngine
import com.example.audio.TvCastManager
import com.example.audio.VoiceRecorderEngine
import com.example.data.CoverArtFetcher
import com.example.data.MediaStoreRepository
import com.example.data.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow

class RetumberoApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    val gaplessPlaybackFlow = MutableStateFlow(true)
    val audioSessionIdFlow = MutableStateFlow(0)
    val audioProcessor = RetumberoAudioProcessor()
    val audioEffectsManager = AudioEffectsManager(audioProcessor)
    val mediaStoreRepository = MediaStoreRepository(application)
    val preferencesRepository = PreferencesRepository(application)
    val playbackController = PlaybackController(
        context = application,
        audioProcessor = audioProcessor,
        mediaStoreRepository = mediaStoreRepository,
        gaplessPlaybackFlow = gaplessPlaybackFlow,
    )
    val visualizerMonitor = SessionVisualizerMonitor(application)
    val speakerTestEngine = SpeakerTestEngine(application)
    val ringtoneMakerEngine = RingtoneMakerEngine(application)
    val voiceRecorderEngine = VoiceRecorderEngine(application)
    val replayGainAnalyzer = ReplayGainAnalyzer(application)
    val coverArtFetcher = CoverArtFetcher(application)
    val audioConverterEngine = AudioConverterEngine(application)
    val tvCastManager = TvCastManager(application)
    val proximityGestureManager = ProximityGestureManager(application)
    val audioRoutingMonitor = AudioRoutingMonitor(application)
    val rtaAndLiveMicEngine = RtaAndLiveMicEngine()
    val songCutterEngine = SongCutterEngine(application)
    val musicAlarmScheduler = MusicAlarmScheduler(
        context = application,
        playbackController = playbackController,
        mediaStoreRepository = mediaStoreRepository,
        preferencesRepository = preferencesRepository,
    )
}
