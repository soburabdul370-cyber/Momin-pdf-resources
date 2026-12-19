package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "momin_user_prefs"
)

data class UserProfilePrefs(
    val displayName: String = "Momin07",
    val roleLabel: String = "Smart Search • Smart Access",
    val avatarUri: String? = null,
    val darkModeEnabled: Boolean = false,
    val caseSensitiveSearch: Boolean = false,
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val ROLE_LABEL = stringPreferencesKey("role_label")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val CASE_SENSITIVE = booleanPreferencesKey("case_sensitive")
    }

    val profileFlow: Flow<UserProfilePrefs> = context.userPrefsDataStore.data.map { prefs ->
        UserProfilePrefs(
            displayName = prefs[Keys.DISPLAY_NAME]?.takeIf { it.isNotBlank() } ?: "Momin07",
            roleLabel = prefs[Keys.ROLE_LABEL]?.takeIf { it.isNotBlank() } ?: "Smart Search • Smart Access",
            avatarUri = prefs[Keys.AVATAR_URI]?.takeIf { it.isNotBlank() },
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: false,
            caseSensitiveSearch = prefs[Keys.CASE_SENSITIVE] ?: false,
        )
    }

    suspend fun updateProfile(displayName: String, roleLabel: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = displayName.trim().ifEmpty { "Momin07" }
            prefs[Keys.ROLE_LABEL] = roleLabel.trim().ifEmpty { "Smart Search • Smart Access" }
        }
    }

    suspend fun updateAvatarUri(uri: String?) {
        context.userPrefsDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(Keys.AVATAR_URI)
            } else {
                prefs[Keys.AVATAR_URI] = uri
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setCaseSensitiveSearch(enabled: Boolean) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.CASE_SENSITIVE] = enabled
        }
    }
}
