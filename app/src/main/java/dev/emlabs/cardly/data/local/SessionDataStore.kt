package dev.emlabs.cardly.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cardly_session_prefs"
)

class SessionDataStore(
    private val context: Context
) {
    val activeEmailFlow: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[KEY_USER_EMAIL]?.takeIf { it.isNotBlank() }
    }

    suspend fun saveEmail(email: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_USER_EMAIL] = email
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(KEY_USER_EMAIL)
        }
    }

    companion object {
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }
}
