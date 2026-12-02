package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import com.example.model.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jahutaDataStore: DataStore<Preferences> by preferencesDataStore(name = "jahuta_prefs")

class PreferencesRepository(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val EVENT_ALERTS = booleanPreferencesKey("event_notifications")
        val COMMUNITY_ALERTS = booleanPreferencesKey("community_notifications")
        val PUBLIC_PROFILE = booleanPreferencesKey("public_profile_visible")
        val SAVED_USER_EMAIL = stringPreferencesKey("saved_user_email")
        val SAVED_USER_NAME = stringPreferencesKey("saved_user_name")
        val SIGNED_OUT_MANUALLY = booleanPreferencesKey("signed_out_manually")
        val NOTIFIED_SHOW_KEYS = stringSetPreferencesKey("notified_show_keys")
    }

    val preferencesFlow: Flow<AppPreferences> = appContext.jahutaDataStore.data.map { prefs ->
        AppPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            eventNotificationsEnabled = prefs[Keys.EVENT_ALERTS] ?: true,
            communityNotificationsEnabled = prefs[Keys.COMMUNITY_ALERTS] ?: true,
            publicProfileVisible = prefs[Keys.PUBLIC_PROFILE] ?: true,
            savedUserEmail = prefs[Keys.SAVED_USER_EMAIL],
            savedUserName = prefs[Keys.SAVED_USER_NAME],
            hasSignedOutManually = prefs[Keys.SIGNED_OUT_MANUALLY] ?: false,
            notifiedShowKeys = prefs[Keys.NOTIFIED_SHOW_KEYS] ?: emptySet()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        appContext.jahutaDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setEventNotifications(enabled: Boolean) {
        appContext.jahutaDataStore.edit { prefs ->
            prefs[Keys.EVENT_ALERTS] = enabled
        }
    }

    suspend fun setCommunityNotifications(enabled: Boolean) {
        appContext.jahutaDataStore.edit { prefs ->
            prefs[Keys.COMMUNITY_ALERTS] = enabled
        }
    }

    suspend fun setPublicProfileVisible(visible: Boolean) {
        appContext.jahutaDataStore.edit { prefs ->
            prefs[Keys.PUBLIC_PROFILE] = visible
        }
    }

    suspend fun saveSignedInAccount(email: String?, displayName: String?) {
        appContext.jahutaDataStore.edit { prefs ->
            if (!email.isNullOrBlank()) {
                prefs[Keys.SAVED_USER_EMAIL] = email.trim()
            }
            if (!displayName.isNullOrBlank()) {
                prefs[Keys.SAVED_USER_NAME] = displayName.trim()
            }
            prefs[Keys.SIGNED_OUT_MANUALLY] = false
        }
    }

    suspend fun markManualSignOut() {
        appContext.jahutaDataStore.edit { prefs ->
            prefs[Keys.SIGNED_OUT_MANUALLY] = true
        }
    }

    suspend fun clearSavedAccount() {
        appContext.jahutaDataStore.edit { prefs ->
            prefs.remove(Keys.SAVED_USER_EMAIL)
            prefs.remove(Keys.SAVED_USER_NAME)
            prefs[Keys.SIGNED_OUT_MANUALLY] = false
        }
    }

    suspend fun markShowNotified(showKey: String) {
        appContext.jahutaDataStore.edit { prefs ->
            val current = prefs[Keys.NOTIFIED_SHOW_KEYS] ?: emptySet()
            prefs[Keys.NOTIFIED_SHOW_KEYS] = (current + showKey).take(100).toSet()
        }
    }
}
