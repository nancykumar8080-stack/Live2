package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CreatorPreferences
import com.example.data.model.StreamLanguage
import com.example.data.model.StreamResolution
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pulseCastDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pulsecast_prefs",
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val CREATOR_NAME = stringPreferencesKey("creator_name")
        val CREATOR_HANDLE = stringPreferencesKey("creator_handle")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val DEFAULT_RESOLUTION = stringPreferencesKey("default_resolution")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val ADAPTIVE_BITRATE = booleanPreferencesKey("adaptive_bitrate")
        val ACTIVE_OVERLAY_ID = longPreferencesKey("active_overlay_id")
    }

    val preferences: Flow<CreatorPreferences> = context.pulseCastDataStore.data.map { prefs ->
        CreatorPreferences(
            creatorName = prefs[Keys.CREATOR_NAME] ?: "ProStreamer",
            creatorHandle = prefs[Keys.CREATOR_HANDLE] ?: "@pulsecast.gg",
            avatarUri = prefs[Keys.AVATAR_URI]?.takeIf { it.isNotBlank() },
            defaultResolution = prefs[Keys.DEFAULT_RESOLUTION] ?: StreamResolution.P720.name,
            defaultFps = prefs[Keys.DEFAULT_FPS] ?: 60,
            defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE] ?: StreamLanguage.HINGLISH.name,
            adaptiveBitrate = prefs[Keys.ADAPTIVE_BITRATE] ?: true,
            activeOverlayId = prefs[Keys.ACTIVE_OVERLAY_ID] ?: 1L,
        )
    }

    suspend fun updateProfile(name: String, handle: String, avatarUri: String?) {
        context.pulseCastDataStore.edit { prefs ->
            prefs[Keys.CREATOR_NAME] = name.trim().ifBlank { "ProStreamer" }
            prefs[Keys.CREATOR_HANDLE] = handle.trim().ifBlank { "@pulsecast.gg" }
            if (avatarUri.isNullOrBlank()) {
                prefs.remove(Keys.AVATAR_URI)
            } else {
                prefs[Keys.AVATAR_URI] = avatarUri
            }
        }
    }

    suspend fun updateEncoderDefaults(
        resolution: String,
        fps: Int,
        language: String,
        adaptiveBitrate: Boolean,
    ) {
        context.pulseCastDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_RESOLUTION] = resolution
            prefs[Keys.DEFAULT_FPS] = fps
            prefs[Keys.DEFAULT_LANGUAGE] = language
            prefs[Keys.ADAPTIVE_BITRATE] = adaptiveBitrate
        }
    }

    suspend fun setActiveOverlay(overlayId: Long) {
        context.pulseCastDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_OVERLAY_ID] = overlayId
        }
    }
}
