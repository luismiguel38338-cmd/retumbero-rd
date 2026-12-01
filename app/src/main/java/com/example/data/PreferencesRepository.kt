package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentColorOption
import com.example.model.AppSettings
import com.example.model.AppThemeOption
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.ReverbType
import com.example.model.SortOption
import com.example.model.SoundEffectsState
import com.example.model.UserPlaylist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.retumberoDataStore: DataStore<Preferences> by preferencesDataStore(name = "retumbero_rd_prefs")

class PreferencesRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
        val EQ_BASS_BOOST = intPreferencesKey("eq_bass_boost")
        val EQ_VIRTUALIZER = intPreferencesKey("eq_virtualizer")

        val FX_RETUMBE = booleanPreferencesKey("fx_retumbe")
        val FX_BASS_ENABLED = booleanPreferencesKey("fx_bass_enabled")
        val FX_BASS_PCT = intPreferencesKey("fx_bass_pct")
        val FX_SURROUND_ENABLED = booleanPreferencesKey("fx_surround_enabled")
        val FX_SURROUND_PCT = intPreferencesKey("fx_surround_pct")
        val FX_REVERB_ENABLED = booleanPreferencesKey("fx_reverb_enabled")
        val FX_REVERB_PCT = intPreferencesKey("fx_reverb_pct")
        val FX_REVERB_TYPE = stringPreferencesKey("fx_reverb_type")
        val FX_AMP_ENABLED = booleanPreferencesKey("fx_amp_enabled")
        val FX_AMP_PCT = intPreferencesKey("fx_amp_pct")
        val FX_NIGHT_COMP = booleanPreferencesKey("fx_night_comp")
        val FX_BALANCE = floatPreferencesKey("fx_balance")

        val SET_THEME = stringPreferencesKey("set_theme")
        val SET_ACCENT = stringPreferencesKey("set_accent")
        val SET_EQ_ALWAYS = booleanPreferencesKey("set_eq_always")
        val SET_GAPLESS = booleanPreferencesKey("set_gapless")
        val SET_CROSSFADE = intPreferencesKey("set_crossfade")
        val SET_SLEEP_TIMER = intPreferencesKey("set_sleep_timer")
        val SET_SHOW_LYRICS = booleanPreferencesKey("set_show_lyrics")
        val SET_HIGH_QUALITY = booleanPreferencesKey("set_high_quality")
        val SET_SORT = stringPreferencesKey("set_sort")
        val SET_NOTIFICATIONS = booleanPreferencesKey("set_notifications")

        val FAVORITE_IDS = stringPreferencesKey("favorite_ids")
        val PLAYLISTS_JSON = stringPreferencesKey("playlists_json")
        val LAST_TRACK_ID = stringPreferencesKey("last_track_id")
    }

    val equalizerStateFlow: Flow<EqualizerState> = context.retumberoDataStore.data.map { prefs ->
        val presetName = prefs[Keys.EQ_PRESET] ?: EqPreset.CUSTOM.name
        val preset = runCatching { EqPreset.valueOf(presetName) }.getOrDefault(EqPreset.CUSTOM)
        val rawBands = prefs[Keys.EQ_BANDS]
        val bands = if (!rawBands.isNullOrBlank()) {
            rawBands.split(",").mapNotNull { it.toFloatOrNull() }.takeIf { it.size == 10 }
                ?: preset.gainsDb
        } else {
            preset.gainsDb
        }
        EqualizerState(
            enabled = prefs[Keys.EQ_ENABLED] ?: true,
            preset = preset,
            bandGainsDb = bands,
            bassBoostPercent = prefs[Keys.EQ_BASS_BOOST] ?: 70,
            virtualizerPercent = prefs[Keys.EQ_VIRTUALIZER] ?: 40,
        )
    }

    val soundEffectsFlow: Flow<SoundEffectsState> = context.retumberoDataStore.data.map { prefs ->
        val reverbTypeName = prefs[Keys.FX_REVERB_TYPE] ?: ReverbType.SALA.name
        val reverbType = runCatching { ReverbType.valueOf(reverbTypeName) }.getOrDefault(ReverbType.SALA)
        SoundEffectsState(
            retumbeMode = prefs[Keys.FX_RETUMBE] ?: false,
            bassBoostEnabled = prefs[Keys.FX_BASS_ENABLED] ?: true,
            bassBoostPercent = prefs[Keys.FX_BASS_PCT] ?: 70,
            surroundEnabled = prefs[Keys.FX_SURROUND_ENABLED] ?: true,
            surroundPercent = prefs[Keys.FX_SURROUND_PCT] ?: 45,
            reverbEnabled = prefs[Keys.FX_REVERB_ENABLED] ?: true,
            reverbPercent = prefs[Keys.FX_REVERB_PCT] ?: 20,
            reverbType = reverbType,
            volumeAmpEnabled = prefs[Keys.FX_AMP_ENABLED] ?: true,
            volumeAmpPercent = prefs[Keys.FX_AMP_PCT] ?: 60,
            nightCompressorEnabled = prefs[Keys.FX_NIGHT_COMP] ?: false,
            balance = prefs[Keys.FX_BALANCE] ?: 0f,
        )
    }

    val settingsFlow: Flow<AppSettings> = context.retumberoDataStore.data.map { prefs ->
        val theme = runCatching {
            AppThemeOption.valueOf(prefs[Keys.SET_THEME] ?: AppThemeOption.DARK.name)
        }.getOrDefault(AppThemeOption.DARK)
        val accent = runCatching {
            AccentColorOption.valueOf(prefs[Keys.SET_ACCENT] ?: AccentColorOption.ORANGE.name)
        }.getOrDefault(AccentColorOption.ORANGE)
        val sort = runCatching {
            SortOption.valueOf(prefs[Keys.SET_SORT] ?: SortOption.TITLE.name)
        }.getOrDefault(SortOption.TITLE)

        AppSettings(
            theme = theme,
            accent = accent,
            eqAlwaysActive = prefs[Keys.SET_EQ_ALWAYS] ?: true,
            gaplessPlayback = prefs[Keys.SET_GAPLESS] ?: true,
            crossfadeSeconds = prefs[Keys.SET_CROSSFADE] ?: 6,
            sleepTimerMinutes = prefs[Keys.SET_SLEEP_TIMER] ?: 0,
            showLyrics = prefs[Keys.SET_SHOW_LYRICS] ?: true,
            highAudioQuality = prefs[Keys.SET_HIGH_QUALITY] ?: true,
            sortOption = sort,
            playbackNotifications = prefs[Keys.SET_NOTIFICATIONS] ?: true,
        )
    }

    val favoriteIdsFlow: Flow<Set<Long>> = context.retumberoDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS]
            ?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    val playlistsFlow: Flow<List<UserPlaylist>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.PLAYLISTS_JSON]
        if (raw.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString<List<UserPlaylist>>(raw) }.getOrDefault(emptyList())
        }
    }

    val lastTrackIdFlow: Flow<Long?> = context.retumberoDataStore.data.map { prefs ->
        prefs[Keys.LAST_TRACK_ID]?.toLongOrNull()
    }

    suspend fun saveEqualizer(state: EqualizerState) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.EQ_ENABLED] = state.enabled
            prefs[Keys.EQ_PRESET] = state.preset.name
            prefs[Keys.EQ_BANDS] = state.bandGainsDb.joinToString(",")
            prefs[Keys.EQ_BASS_BOOST] = state.bassBoostPercent
            prefs[Keys.EQ_VIRTUALIZER] = state.virtualizerPercent
        }
    }

    suspend fun saveSoundEffects(state: SoundEffectsState) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.FX_RETUMBE] = state.retumbeMode
            prefs[Keys.FX_BASS_ENABLED] = state.bassBoostEnabled
            prefs[Keys.FX_BASS_PCT] = state.bassBoostPercent
            prefs[Keys.FX_SURROUND_ENABLED] = state.surroundEnabled
            prefs[Keys.FX_SURROUND_PCT] = state.surroundPercent
            prefs[Keys.FX_REVERB_ENABLED] = state.reverbEnabled
            prefs[Keys.FX_REVERB_PCT] = state.reverbPercent
            prefs[Keys.FX_REVERB_TYPE] = state.reverbType.name
            prefs[Keys.FX_AMP_ENABLED] = state.volumeAmpEnabled
            prefs[Keys.FX_AMP_PCT] = state.volumeAmpPercent
            prefs[Keys.FX_NIGHT_COMP] = state.nightCompressorEnabled
            prefs[Keys.FX_BALANCE] = state.balance
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.SET_THEME] = settings.theme.name
            prefs[Keys.SET_ACCENT] = settings.accent.name
            prefs[Keys.SET_EQ_ALWAYS] = settings.eqAlwaysActive
            prefs[Keys.SET_GAPLESS] = settings.gaplessPlayback
            prefs[Keys.SET_CROSSFADE] = settings.crossfadeSeconds
            prefs[Keys.SET_SLEEP_TIMER] = settings.sleepTimerMinutes
            prefs[Keys.SET_SHOW_LYRICS] = settings.showLyrics
            prefs[Keys.SET_HIGH_QUALITY] = settings.highAudioQuality
            prefs[Keys.SET_SORT] = settings.sortOption.name
            prefs[Keys.SET_NOTIFICATIONS] = settings.playbackNotifications
        }
    }

    suspend fun toggleFavorite(trackId: Long) {
        context.retumberoDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]
                ?.split(",")
                ?.mapNotNull { it.toLongOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(trackId)) {
                current.remove(trackId)
            }
            prefs[Keys.FAVORITE_IDS] = current.joinToString(",")
        }
    }

    suspend fun savePlaylists(playlists: List<UserPlaylist>) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.PLAYLISTS_JSON] = json.encodeToString(playlists)
        }
    }

    suspend fun saveLastTrackId(trackId: Long) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.LAST_TRACK_ID] = trackId.toString()
        }
    }
}
