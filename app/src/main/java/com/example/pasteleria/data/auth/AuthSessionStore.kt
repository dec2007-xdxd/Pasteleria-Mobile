package com.example.pasteleria.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.authSessionDataStore by preferencesDataStore(name = "admin_session")

class AuthSessionStore(context: Context, private val vault: KeystoreVault) {
    private val store = context.applicationContext.authSessionDataStore
    private val sessionKey = stringPreferencesKey("encrypted_session_token")

    suspend fun save(token: String) {
        val encrypted = vault.encrypt(token, "persistent-session")
        store.edit { it[sessionKey] = encrypted }
    }

    suspend fun read(): String? {
        val encrypted = store.data.first()[sessionKey] ?: return null
        return runCatching { vault.decrypt(encrypted, "persistent-session") }
            .getOrElse {
                clear()
                null
            }
    }

    suspend fun clear() {
        store.edit { it.remove(sessionKey) }
    }
}
