package com.viwa.mobile.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "profile_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val KEY_NICKNAME = stringPreferencesKey("nickname")
        private val KEY_AVATAR_PATH = stringPreferencesKey("avatar_path")
    }

    val nickname: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_NICKNAME] ?: "小可爱"
    }

    val avatarPath: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_AVATAR_PATH]
    }

    suspend fun saveNickname(nickname: String) {
        context.dataStore.edit { it[KEY_NICKNAME] = nickname }
    }

    suspend fun saveAvatarPath(path: String?) {
        context.dataStore.edit { prefs ->
            if (path != null) prefs[KEY_AVATAR_PATH] = path
            else prefs.remove(KEY_AVATAR_PATH)
        }
    }
}
