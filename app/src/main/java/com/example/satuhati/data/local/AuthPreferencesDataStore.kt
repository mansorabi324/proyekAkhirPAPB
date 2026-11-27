package com.example.satuhati.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "satuhati_auth_prefs"
)

class AuthPreferencesDataStore(
    private val context: Context
) {
    companion object {
        private val LAST_USED_EMAIL_KEY = stringPreferencesKey("last_used_email")
    }

    val lastUsedEmail: Flow<String> = context.authDataStore.data.map { preferences ->
        preferences[LAST_USED_EMAIL_KEY] ?: ""
    }

    suspend fun saveLastUsedEmail(email: String) {
        val trimmed = email.trim()
        if (trimmed.isNotBlank()) {
            context.authDataStore.edit { preferences ->
                preferences[LAST_USED_EMAIL_KEY] = trimmed
            }
        }
    }
}
