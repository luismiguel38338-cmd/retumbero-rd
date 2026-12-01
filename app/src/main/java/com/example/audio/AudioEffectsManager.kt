package com.example.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import androidx.media3.common.C
import com.example.model.EqualizerState
import com.example.model.SoundEffectsState
import kotlin.math.max

/**
 * Manages Android native audiofx effects (BassBoost, Virtualizer, PresetReverb, LoudnessEnhancer)
 * bound directly to ExoPlayer's audioSessionId, working in harmony with RetumberoAudioProcessor.
 */
class AudioEffectsManager(
    private val audioProcessor: RetumberoAudioProcessor,
) {
    private var currentSessionId: Int = C.AUDIO_SESSION_ID_UNSET
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var presetReverb: PresetReverb? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    private var lastEqState = EqualizerState()
    private var lastEffectsState = SoundEffectsState()
    private var eqAlwaysActive = true
    private var highQuality = true

    fun attachToSession(sessionId: Int) {
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId == 0) return
        if (sessionId == currentSessionId && bassBoost != null) {
            applyStates(lastEqState, lastEffectsState, eqAlwaysActive, highQuality)
            return
        }

        releaseEffects()
        currentSessionId = sessionId

        var bassOk = false
        var virtOk = false
        var loudOk = false

        runCatching {
            bassBoost = BassBoost(0, sessionId).also {
                bassOk = it.strengthSupported
            }
        }
        runCatching {
            virtualizer = Virtualizer(0, sessionId).also {
                virtOk = it.strengthSupported
            }
        }
        runCatching {
            presetReverb = PresetReverb(0, sessionId)
        }
        runCatching {
            loudnessEnhancer = LoudnessEnhancer(sessionId).also {
                loudOk = true
            }
        }

        audioProcessor.setHardwareCapabilities(
            bassSupported = bassOk,
            virtualizerSupported = virtOk,
            loudnessSupported = loudOk,
        )
        applyStates(lastEqState, lastEffectsState, eqAlwaysActive, highQuality)
    }

    fun applyStates(
        equalizer: EqualizerState,
        effects: SoundEffectsState,
        alwaysActive: Boolean,
        highAudioQuality: Boolean,
    ) {
        lastEqState = equalizer
        lastEffectsState = effects
        eqAlwaysActive = alwaysActive
        highQuality = highAudioQuality

        audioProcessor.updateSettings(
            equalizer = equalizer,
            effects = effects,
            alwaysActive = alwaysActive,
            highQuality = highAudioQuality,
        )

        // 1. Native BassBoost (0..1000)
        runCatching {
            bassBoost?.let { bb ->
                val enabled = effects.retumbeMode || effects.bassBoostEnabled || equalizer.enabled
                val pct = when {
                    effects.retumbeMode -> max(effects.bassBoostPercent, 95)
                    effects.bassBoostEnabled -> effects.bassBoostPercent
                    equalizer.enabled -> equalizer.bassBoostPercent
                    else -> 0
                }
                bb.enabled = enabled && pct > 0
                if (bb.enabled && bb.strengthSupported) {
                    bb.setStrength(((pct.coerceIn(0, 100) / 100f) * 1000f).toInt().toShort())
                }
            }
        }

        // 2. Native Virtualizer (0..1000)
        runCatching {
            virtualizer?.let { virt ->
                val pct = when {
                    effects.surroundEnabled -> effects.surroundPercent
                    equalizer.enabled -> equalizer.virtualizerPercent
                    else -> 0
                }
                virt.enabled = pct > 0
                if (virt.enabled && virt.strengthSupported) {
                    virt.setStrength(((pct.coerceIn(0, 100) / 100f) * 1000f).toInt().toShort())
                }
            }
        }

        // 3. Native PresetReverb (Sala / Placa / Hall)
        runCatching {
            presetReverb?.let { rev ->
                val active = effects.reverbEnabled && effects.reverbPercent > 0
                rev.enabled = active
                if (active) {
                    rev.preset = effects.reverbType.androidPreset
                }
            }
        }

        // 4. Native LoudnessEnhancer (0..1200 mB)
        runCatching {
            loudnessEnhancer?.let { le ->
                val active = effects.retumbeMode || (effects.volumeAmpEnabled && effects.volumeAmpPercent > 0)
                le.enabled = active
                if (active) {
                    val gainMb = if (effects.retumbeMode) {
                        750 + (effects.volumeAmpPercent * 4)
                    } else {
                        effects.volumeAmpPercent * 9
                    }
                    le.setTargetGain(gainMb.coerceIn(0, 1200))
                }
            }
        }
    }

    fun releaseEffects() {
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { presetReverb?.release() }
        runCatching { loudnessEnhancer?.release() }
        bassBoost = null
        virtualizer = null
        presetReverb = null
        loudnessEnhancer = null
        currentSessionId = C.AUDIO_SESSION_ID_UNSET
    }
}
