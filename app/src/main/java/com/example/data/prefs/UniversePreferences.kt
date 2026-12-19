package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.universeDataStore: DataStore<Preferences> by preferencesDataStore(name = "little_universe_prefs")

data class AudioVisualSettings(
    val activeProfileId: String = "didi",
    val hasSeenWelcome: Boolean = false,
    val masterVolume: Float = 0.75f,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.80f,
    val isMuted: Boolean = false,
    val quietMode: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val lastAutoSaveAt: Long = 0L
)

class UniversePreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val HAS_SEEN_WELCOME = booleanPreferencesKey("has_seen_welcome")
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val IS_MUTED = booleanPreferencesKey("is_muted")
        val QUIET_MODE = booleanPreferencesKey("quiet_mode")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val LAST_AUTOSAVE_AT = longPreferencesKey("last_autosave_at")
    }

    val settingsFlow: Flow<AudioVisualSettings> = context.universeDataStore.data.map { p ->
        AudioVisualSettings(
            activeProfileId = p[Keys.ACTIVE_PROFILE_ID] ?: "didi",
            hasSeenWelcome = p[Keys.HAS_SEEN_WELCOME] ?: false,
            masterVolume = p[Keys.MASTER_VOLUME] ?: 0.75f,
            musicVolume = p[Keys.MUSIC_VOLUME] ?: 0.45f,
            sfxVolume = p[Keys.SFX_VOLUME] ?: 0.80f,
            isMuted = p[Keys.IS_MUTED] ?: false,
            quietMode = p[Keys.QUIET_MODE] ?: false,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            lastAutoSaveAt = p[Keys.LAST_AUTOSAVE_AT] ?: 0L
        )
    }

    suspend fun setActiveProfile(profileId: String) {
        context.universeDataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = profileId }
    }

    suspend fun setHasSeenWelcome(seen: Boolean) {
        context.universeDataStore.edit { it[Keys.HAS_SEEN_WELCOME] = seen }
    }

    suspend fun updateMasterVolume(v: Float) {
        context.universeDataStore.edit { it[Keys.MASTER_VOLUME] = v.coerceIn(0f, 1f) }
    }

    suspend fun updateMusicVolume(v: Float) {
        context.universeDataStore.edit { it[Keys.MUSIC_VOLUME] = v.coerceIn(0f, 1f) }
    }

    suspend fun updateSfxVolume(v: Float) {
        context.universeDataStore.edit { it[Keys.SFX_VOLUME] = v.coerceIn(0f, 1f) }
    }

    suspend fun setMuted(muted: Boolean) {
        context.universeDataStore.edit { it[Keys.IS_MUTED] = muted }
    }

    suspend fun setQuietMode(quiet: Boolean) {
        context.universeDataStore.edit { it[Keys.QUIET_MODE] = quiet }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.universeDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setReducedMotion(reduced: Boolean) {
        context.universeDataStore.edit { it[Keys.REDUCED_MOTION] = reduced }
    }

    suspend fun recordAutoSave(timestamp: Long = System.currentTimeMillis()) {
        context.universeDataStore.edit { it[Keys.LAST_AUTOSAVE_AT] = timestamp }
    }
}
