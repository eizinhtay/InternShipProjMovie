package com.kbzbank.internshipproj.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "auth")

class TokenStore(private val context: Context) {
    private val accessTokenKey = stringPreferencesKey("access_token")

    val accessToken: Flow<String?> = context.authDataStore.data.map { it[accessTokenKey] }

    suspend fun save(token: String) {
        context.authDataStore.edit { it[accessTokenKey] = token }
    }

    suspend fun clear() {
        context.authDataStore.edit { it.remove(accessTokenKey) }
    }
}
