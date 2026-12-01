package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface RetumberoRoute {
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
}
