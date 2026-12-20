package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "school_session")

class SessionManager(private val context: Context) {
  private val keyLoggedInUserId = longPreferencesKey("logged_in_user_id")

  val loggedInUserId: Flow<Long?> = context.sessionDataStore.data.map { prefs ->
    val id = prefs[keyLoggedInUserId] ?: -1L
    if (id > 0L) id else null
  }

  suspend fun saveSession(userId: Long) {
    context.sessionDataStore.edit { prefs ->
      prefs[keyLoggedInUserId] = userId
    }
  }

  suspend fun clearSession() {
    context.sessionDataStore.edit { prefs ->
      prefs.remove(keyLoggedInUserId)
    }
  }
}
