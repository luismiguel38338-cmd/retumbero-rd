package com.example

import android.app.Application
import com.example.audio.AudioEffectsManager
import com.example.audio.PlaybackController
import com.example.audio.RetumberoAudioProcessor
import com.example.data.MediaStoreRepository
import com.example.data.PreferencesRepository

class RetumberoApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    val gaplessPlaybackFlow = kotlinx.coroutines.flow.MutableStateFlow(true)
    val audioSessionIdFlow = kotlinx.coroutines.flow.MutableStateFlow(0)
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
    val visualizerMonitor = com.example.audio.SessionVisualizerMonitor(application)
    val speakerTestEngine = com.example.audio.SpeakerTestEngine(application)
    val ringtoneMakerEngine = com.example.audio.RingtoneMakerEngine(application)
}
