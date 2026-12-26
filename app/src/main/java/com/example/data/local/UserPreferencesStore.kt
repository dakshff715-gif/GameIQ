package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameIqDataStore: DataStore<Preferences> by preferencesDataStore(name = "gameiq_prefs")

class UserPreferencesStore(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val SELECTED_GAME_ID = stringPreferencesKey("selected_game_id")
        val COACHING_INTENSITY = stringPreferencesKey("coaching_intensity")
        val OCR_AUTO_FILL = booleanPreferencesKey("ocr_auto_fill")
        val NEON_GLOW = booleanPreferencesKey("neon_glow")
        val TRAINING_REMINDER = stringPreferencesKey("training_reminder")
    }

    val activeUserIdFlow: Flow<String?> = context.gameIqDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_USER_ID]
    }

    val selectedGameIdFlow: Flow<String> = context.gameIqDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_GAME_ID] ?: "free_fire"
    }

    val appSettingsFlow: Flow<AppSettings> = context.gameIqDataStore.data.map { prefs ->
        AppSettings(
            coachingIntensity = prefs[Keys.COACHING_INTENSITY] ?: "Competitive",
            ocrAutoFillEnabled = prefs[Keys.OCR_AUTO_FILL] ?: true,
            neonGlowEffects = prefs[Keys.NEON_GLOW] ?: true,
            dailyTrainingReminderLabel = prefs[Keys.TRAINING_REMINDER] ?: "15–30 min daily drills"
        )
    }

    suspend fun setActiveUserId(userId: String?) {
        context.gameIqDataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.ACTIVE_USER_ID)
            } else {
                prefs[Keys.ACTIVE_USER_ID] = userId
            }
        }
    }

    suspend fun setSelectedGameId(gameId: String) {
        context.gameIqDataStore.edit { prefs ->
            prefs[Keys.SELECTED_GAME_ID] = gameId
        }
    }

    suspend fun updateSettings(settings: AppSettings) {
        context.gameIqDataStore.edit { prefs ->
            prefs[Keys.COACHING_INTENSITY] = settings.coachingIntensity
            prefs[Keys.OCR_AUTO_FILL] = settings.ocrAutoFillEnabled
            prefs[Keys.NEON_GLOW] = settings.neonGlowEffects
            prefs[Keys.TRAINING_REMINDER] = settings.dailyTrainingReminderLabel
        }
    }
}
