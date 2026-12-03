package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "hiba_session_prefs",
)

class SessionPreferences(private val context: Context) {
  private val loggedInUserIdKey = longPreferencesKey("logged_in_user_id")

  val loggedInUserId: Flow<Long?> =
    context.sessionDataStore.data.map { prefs ->
      prefs[loggedInUserIdKey]?.takeIf { it > 0L }
    }

  suspend fun saveLoggedInUserId(userId: Long) {
    context.sessionDataStore.edit { prefs ->
      prefs[loggedInUserIdKey] = userId
    }
  }

  suspend fun clearSession() {
    context.sessionDataStore.edit { prefs ->
      prefs.remove(loggedInUserIdKey)
    }
  }
}
