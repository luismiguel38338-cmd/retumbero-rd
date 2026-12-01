package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface RetumberoRoute {
    @Serializable
    data object Splash : RetumberoRoute

    @Serializable
    data object Home : RetumberoRoute

    @Serializable
    data object Player : RetumberoRoute

    @Serializable
    data object Equalizer : RetumberoRoute

    @Serializable
    data object Effects : RetumberoRoute

    @Serializable
    data class Library(val focusSearch: Boolean = false) : RetumberoRoute

    @Serializable
    data object Settings : RetumberoRoute

    @Serializable
    data object PartyMode : RetumberoRoute

    @Serializable
    data object SpeakerTest : RetumberoRoute

    @Serializable
    data class RingtoneMaker(val trackId: Long? = null) : RetumberoRoute

    @Serializable
    data object CarMode : RetumberoRoute

    @Serializable
    data object SubwooferConnection : RetumberoRoute

    @Serializable
    data class EditTrack(val trackId: Long? = null) : RetumberoRoute

    @Serializable
    data object DuplicateCleaner : RetumberoRoute

    @Serializable
    data class ShareTrack(val trackId: Long? = null) : RetumberoRoute

    @Serializable
    data object VoiceRecorder : RetumberoRoute

    @Serializable
    data object SpeedPitch : RetumberoRoute

    @Serializable
    data object BackupRestore : RetumberoRoute

    @Serializable
    data object MusicAlarm : RetumberoRoute

    @Serializable
    data object Folders : RetumberoRoute

    @Serializable
    data object Videos : RetumberoRoute

    @Serializable
    data object EvenVolume : RetumberoRoute

    @Serializable
    data object HiddenFolders : RetumberoRoute

    @Serializable
    data object CastToTv : RetumberoRoute

    @Serializable
    data object AndroidAuto : RetumberoRoute

    @Serializable
    data object AutoCoverArt : RetumberoRoute

    @Serializable
    data object Converter : RetumberoRoute

    @Serializable
    data object ShakeToSkip : RetumberoRoute

    @Serializable
    data object History : RetumberoRoute

    @Serializable
    data object ResumeListening : RetumberoRoute

    @Serializable
    data object FloatingPlayer : RetumberoRoute

    @Serializable
    data object AlarmRinging : RetumberoRoute
}
