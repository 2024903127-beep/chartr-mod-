package com.chartr.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.chartr.app.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserDataStore(private val context: Context) {

    companion object {
        val KEY_ID      = stringPreferencesKey("user_id")
        val KEY_NAME    = stringPreferencesKey("user_name")
        val KEY_PHONE   = stringPreferencesKey("user_phone")
        val KEY_AGE     = intPreferencesKey("user_age")
        val KEY_WALLET  = doublePreferencesKey("user_wallet")
    }

    val user: Flow<User?> = context.dataStore.data.map { prefs ->
        val id = prefs[KEY_ID] ?: return@map null
        User(
            id      = id,
            name    = prefs[KEY_NAME]   ?: "",
            phone   = prefs[KEY_PHONE]  ?: "",
            age     = prefs[KEY_AGE]    ?: 0,
            walletBalance = prefs[KEY_WALLET] ?: 200.0
        )
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ID]     = user.id
            prefs[KEY_NAME]   = user.name
            prefs[KEY_PHONE]  = user.phone
            prefs[KEY_AGE]    = user.age
            prefs[KEY_WALLET] = user.walletBalance
        }
    }

    suspend fun updateWallet(balance: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_WALLET] = balance
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit { it.clear() }
    }
}
