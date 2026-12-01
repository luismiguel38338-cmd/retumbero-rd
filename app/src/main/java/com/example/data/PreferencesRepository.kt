package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.MusicAlarmConfig
import com.example.model.PlaybackHistoryItem
import com.example.model.ResumeProgressItem
import com.example.model.RetumberoBackupBundle
import com.example.model.ReverbType
import com.example.model.SortOption
import com.example.model.SoundEffectsState
import com.example.model.Track
import com.example.model.TrackMetadataOverride
import com.example.model.UserPlaylist
import com.example.model.VoiceRecordingItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.retumberoDataStore: DataStore<Preferences> by preferencesDataStore(name = "retumbero_rd_prefs")

class PreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private object Keys {
        val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")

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
        val FX_SUBWOOFER_MODE = booleanPreferencesKey("fx_subwoofer_mode")
        val FX_SUBWOOFER_PCT = intPreferencesKey("fx_subwoofer_pct")

        val SET_SPEAKER_PROTECTION = booleanPreferencesKey("set_speaker_protection")
        val SET_DANGER_WARN = booleanPreferencesKey("set_danger_warn")
        val SET_SMOOTH_EQ = booleanPreferencesKey("set_smooth_eq")
        val SET_SAFE_VOL_PCT = intPreferencesKey("set_safe_vol_pct")
        val SET_GAPLESS = booleanPreferencesKey("set_gapless")
        val SET_CROSSFADE = intPreferencesKey("set_crossfade")
        val SET_SLEEP_TIMER = intPreferencesKey("set_sleep_timer")
        val SET_KEEP_SCREEN_ON = booleanPreferencesKey("set_keep_screen_on")
        val SET_SHOW_LYRICS = booleanPreferencesKey("set_show_lyrics")
        val SET_HIGH_QUALITY = booleanPreferencesKey("set_high_quality")
        val SET_SORT = stringPreferencesKey("set_sort")
        val SET_NOTIFICATIONS = booleanPreferencesKey("set_notifications")
        val SET_EVEN_VOLUME = booleanPreferencesKey("set_even_volume")
        val SET_SHAKE_SKIP = booleanPreferencesKey("set_shake_skip")
        val SET_SHAKE_SENS = floatPreferencesKey("set_shake_sens")
        val SET_FLOATING_PLAYER = booleanPreferencesKey("set_floating_player")
        val SET_SPEED = floatPreferencesKey("set_speed")
        val SET_PITCH = intPreferencesKey("set_pitch")

        val FAVORITE_IDS = stringPreferencesKey("favorite_ids")
        val PLAYLISTS_JSON = stringPreferencesKey("playlists_json")
        val LAST_TRACK_ID = stringPreferencesKey("last_track_id")
        val METADATA_OVERRIDES_JSON = stringPreferencesKey("metadata_overrides_json")
        val HIDDEN_FOLDERS_JSON = stringPreferencesKey("hidden_folders_json")
        val HISTORY_JSON = stringPreferencesKey("playback_history_json")
        val RESUME_JSON = stringPreferencesKey("resume_progress_json")
        val ALARM_JSON = stringPreferencesKey("music_alarm_json")
        val VOICE_RECORDINGS_JSON = stringPreferencesKey("voice_recordings_json")
        val REPLAY_GAIN_JSON = stringPreferencesKey("replay_gain_json")
        val LAST_BACKUP_MS = longPreferencesKey("last_backup_ms")
    }

    val tutorialSeenFlow: Flow<Boolean> = context.retumberoDataStore.data.map { prefs ->
        prefs[Keys.TUTORIAL_SEEN] ?: false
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
            subwooferMode = prefs[Keys.FX_SUBWOOFER_MODE] ?: false,
            subwooferLevelPercent = prefs[Keys.FX_SUBWOOFER_PCT] ?: 80,
        )
    }

    val settingsFlow: Flow<AppSettings> = context.retumberoDataStore.data.map { prefs ->
        val sort = runCatching {
            SortOption.valueOf(prefs[Keys.SET_SORT] ?: SortOption.TITLE.name)
        }.getOrDefault(SortOption.TITLE)

        AppSettings(
            speakerProtection = prefs[Keys.SET_SPEAKER_PROTECTION] ?: true,
            dangerousLevelWarning = prefs[Keys.SET_DANGER_WARN] ?: true,
            smoothEqTransitions = prefs[Keys.SET_SMOOTH_EQ] ?: true,
            safeVolumeLimitPercent = prefs[Keys.SET_SAFE_VOL_PCT] ?: 90,
            gaplessPlayback = prefs[Keys.SET_GAPLESS] ?: true,
            crossfadeSeconds = prefs[Keys.SET_CROSSFADE] ?: 6,
            sleepTimerMinutes = prefs[Keys.SET_SLEEP_TIMER] ?: 0,
            keepScreenOn = prefs[Keys.SET_KEEP_SCREEN_ON] ?: false,
            showLyrics = prefs[Keys.SET_SHOW_LYRICS] ?: true,
            highAudioQuality = prefs[Keys.SET_HIGH_QUALITY] ?: true,
            sortOption = sort,
            playbackNotifications = prefs[Keys.SET_NOTIFICATIONS] ?: true,
            evenVolumeEnabled = prefs[Keys.SET_EVEN_VOLUME] ?: false,
            shakeToChangeEnabled = prefs[Keys.SET_SHAKE_SKIP] ?: false,
            shakeSensitivity = prefs[Keys.SET_SHAKE_SENS] ?: 0.65f,
            floatingPlayerEnabled = prefs[Keys.SET_FLOATING_PLAYER] ?: false,
            playbackSpeed = prefs[Keys.SET_SPEED] ?: 1.0f,
            playbackPitchSemitones = prefs[Keys.SET_PITCH] ?: 0,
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
        if (raw.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<UserPlaylist>>(raw) }.getOrDefault(emptyList())
    }

    val lastTrackIdFlow: Flow<Long?> = context.retumberoDataStore.data.map { prefs ->
        prefs[Keys.LAST_TRACK_ID]?.toLongOrNull()
    }

    val metadataOverridesFlow: Flow<Map<Long, TrackMetadataOverride>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.METADATA_OVERRIDES_JSON]
        if (raw.isNullOrBlank()) emptyMap()
        else runCatching {
            json.decodeFromString<List<TrackMetadataOverride>>(raw).associateBy { it.trackId }
        }.getOrDefault(emptyMap())
    }

    val hiddenFoldersFlow: Flow<Set<String>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.HIDDEN_FOLDERS_JSON]
        if (raw.isNullOrBlank()) emptySet()
        else runCatching { json.decodeFromString<Set<String>>(raw) }.getOrDefault(emptySet())
    }

    val playbackHistoryFlow: Flow<List<PlaybackHistoryItem>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.HISTORY_JSON]
        if (raw.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<PlaybackHistoryItem>>(raw) }.getOrDefault(emptyList())
    }

    val resumeProgressFlow: Flow<Map<Long, ResumeProgressItem>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.RESUME_JSON]
        if (raw.isNullOrBlank()) emptyMap()
        else runCatching {
            json.decodeFromString<List<ResumeProgressItem>>(raw).associateBy { it.trackId }
        }.getOrDefault(emptyMap())
    }

    val alarmConfigFlow: Flow<MusicAlarmConfig> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.ALARM_JSON]
        if (raw.isNullOrBlank()) MusicAlarmConfig()
        else runCatching { json.decodeFromString<MusicAlarmConfig>(raw) }.getOrDefault(MusicAlarmConfig())
    }

    val voiceRecordingsFlow: Flow<List<VoiceRecordingItem>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.VOICE_RECORDINGS_JSON]
        if (raw.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString<List<VoiceRecordingItem>>(raw) }.getOrDefault(emptyList())
    }

    val replayGainCacheFlow: Flow<Map<Long, Float>> = context.retumberoDataStore.data.map { prefs ->
        val raw = prefs[Keys.REPLAY_GAIN_JSON]
        if (raw.isNullOrBlank()) emptyMap()
        else runCatching { json.decodeFromString<Map<Long, Float>>(raw) }.getOrDefault(emptyMap())
    }

    val lastBackupMsFlow: Flow<Long> = context.retumberoDataStore.data.map { prefs ->
        prefs[Keys.LAST_BACKUP_MS] ?: 0L
    }

    suspend fun setTutorialSeen(seen: Boolean) {
        context.retumberoDataStore.edit { it[Keys.TUTORIAL_SEEN] = seen }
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
            prefs[Keys.FX_SUBWOOFER_MODE] = state.subwooferMode
            prefs[Keys.FX_SUBWOOFER_PCT] = state.subwooferLevelPercent
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.SET_SPEAKER_PROTECTION] = settings.speakerProtection
            prefs[Keys.SET_DANGER_WARN] = settings.dangerousLevelWarning
            prefs[Keys.SET_SMOOTH_EQ] = settings.smoothEqTransitions
            prefs[Keys.SET_SAFE_VOL_PCT] = settings.safeVolumeLimitPercent
            prefs[Keys.SET_GAPLESS] = settings.gaplessPlayback
            prefs[Keys.SET_CROSSFADE] = settings.crossfadeSeconds
            prefs[Keys.SET_SLEEP_TIMER] = settings.sleepTimerMinutes
            prefs[Keys.SET_KEEP_SCREEN_ON] = settings.keepScreenOn
            prefs[Keys.SET_SHOW_LYRICS] = settings.showLyrics
            prefs[Keys.SET_HIGH_QUALITY] = settings.highAudioQuality
            prefs[Keys.SET_SORT] = settings.sortOption.name
            prefs[Keys.SET_NOTIFICATIONS] = settings.playbackNotifications
            prefs[Keys.SET_EVEN_VOLUME] = settings.evenVolumeEnabled
            prefs[Keys.SET_SHAKE_SKIP] = settings.shakeToChangeEnabled
            prefs[Keys.SET_SHAKE_SENS] = settings.shakeSensitivity
            prefs[Keys.SET_FLOATING_PLAYER] = settings.floatingPlayerEnabled
            prefs[Keys.SET_SPEED] = settings.playbackSpeed
            prefs[Keys.SET_PITCH] = settings.playbackPitchSemitones
        }
    }

    suspend fun resetAllSettings() {
        saveEqualizer(EqualizerState())
        saveSoundEffects(SoundEffectsState())
        saveSettings(AppSettings())
    }

    suspend fun toggleFavorite(trackId: Long) {
        context.retumberoDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS]
                ?.split(",")
                ?.mapNotNull { it.toLongOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(trackId)) current.remove(trackId)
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

    suspend fun saveTrackOverride(override: TrackMetadataOverride) {
        context.retumberoDataStore.edit { prefs ->
            val current = prefs[Keys.METADATA_OVERRIDES_JSON]?.let {
                runCatching { json.decodeFromString<List<TrackMetadataOverride>>(it) }.getOrDefault(emptyList())
            }.orEmpty().associateBy { it.trackId }.toMutableMap()
            current[override.trackId] = override
            prefs[Keys.METADATA_OVERRIDES_JSON] = json.encodeToString(current.values.toList())
        }
    }

    suspend fun toggleHiddenFolder(folderPath: String) {
        context.retumberoDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_FOLDERS_JSON]?.let {
                runCatching { json.decodeFromString<Set<String>>(it) }.getOrDefault(emptySet())
            }.orEmpty().toMutableSet()
            if (!current.add(folderPath)) current.remove(folderPath)
            prefs[Keys.HIDDEN_FOLDERS_JSON] = json.encodeToString(current)
        }
    }

    suspend fun recordPlaybackHistory(track: Track) {
        context.retumberoDataStore.edit { prefs ->
            val now = System.currentTimeMillis()
            val list = prefs[Keys.HISTORY_JSON]?.let {
                runCatching { json.decodeFromString<List<PlaybackHistoryItem>>(it) }.getOrDefault(emptyList())
            }.orEmpty().toMutableList()
            // Avoid consecutive duplicate within 2 minutes
            val head = list.firstOrNull()
            if (head != null && head.trackId == track.id && (now - head.playedAtMs) < 120_000L) {
                list[0] = head.copy(playedAtMs = now)
            } else {
                list.add(
                    0,
                    PlaybackHistoryItem(
                        trackId = track.id,
                        title = track.title,
                        artist = track.artist,
                        albumArtUri = track.albumArtUri?.toString(),
                        playedAtMs = now,
                    ),
                )
            }
            prefs[Keys.HISTORY_JSON] = json.encodeToString(list.take(100))
        }
    }

    suspend fun saveResumePosition(trackId: Long, positionMs: Long, durationMs: Long) {
        if (durationMs <= 10_000L) return
        context.retumberoDataStore.edit { prefs ->
            val map = prefs[Keys.RESUME_JSON]?.let {
                runCatching { json.decodeFromString<List<ResumeProgressItem>>(it) }.getOrDefault(emptyList())
            }.orEmpty().associateBy { it.trackId }.toMutableMap()

            if (positionMs < 3000L || positionMs > durationMs - 4000L) {
                map.remove(trackId)
            } else {
                map[trackId] = ResumeProgressItem(
                    trackId = trackId,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    updatedAtMs = System.currentTimeMillis(),
                )
            }
            val sorted = map.values.sortedByDescending { it.updatedAtMs }.take(40)
            prefs[Keys.RESUME_JSON] = json.encodeToString(sorted)
        }
    }

    suspend fun saveAlarmConfig(config: MusicAlarmConfig) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.ALARM_JSON] = json.encodeToString(config)
        }
    }

    suspend fun saveVoiceRecordings(recordings: List<VoiceRecordingItem>) {
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.VOICE_RECORDINGS_JSON] = json.encodeToString(recordings)
        }
    }

    suspend fun saveReplayGainEntry(trackId: Long, gainLinear: Float) {
        context.retumberoDataStore.edit { prefs ->
            val map = prefs[Keys.REPLAY_GAIN_JSON]?.let {
                runCatching { json.decodeFromString<Map<Long, Float>>(it) }.getOrDefault(emptyMap())
            }.orEmpty().toMutableMap()
            map[trackId] = gainLinear
            prefs[Keys.REPLAY_GAIN_JSON] = json.encodeToString(map)
        }
    }

    suspend fun createBackupJson(): String {
        val now = System.currentTimeMillis()
        val bundle = RetumberoBackupBundle(
            createdAtMs = now,
            equalizer = equalizerStateFlow.first(),
            effects = soundEffectsFlow.first(),
            settings = settingsFlow.first(),
            playlists = playlistsFlow.first(),
            favoriteIds = favoriteIdsFlow.first(),
            hiddenFolders = hiddenFoldersFlow.first(),
            metadataOverrides = metadataOverridesFlow.first().values.toList(),
            alarmConfig = alarmConfigFlow.first(),
        )
        context.retumberoDataStore.edit { it[Keys.LAST_BACKUP_MS] = now }
        return json.encodeToString(bundle)
    }

    suspend fun restoreFromBackupJson(rawJson: String): Boolean {
        val bundle = runCatching { json.decodeFromString<RetumberoBackupBundle>(rawJson) }.getOrNull()
            ?: return false
        saveEqualizer(bundle.equalizer)
        saveSoundEffects(bundle.effects)
        saveSettings(bundle.settings)
        savePlaylists(bundle.playlists)
        saveAlarmConfig(bundle.alarmConfig)
        context.retumberoDataStore.edit { prefs ->
            prefs[Keys.FAVORITE_IDS] = bundle.favoriteIds.joinToString(",")
            prefs[Keys.HIDDEN_FOLDERS_JSON] = json.encodeToString(bundle.hiddenFolders)
            prefs[Keys.METADATA_OVERRIDES_JSON] = json.encodeToString(bundle.metadataOverrides)
        }
        return true
    }
}
