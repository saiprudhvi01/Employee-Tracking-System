package com.company.employeetracker.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_tokens")

object TokenManager {
    private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
    private val USER_ID_KEY = stringPreferencesKey("user_id")
    private val USER_NAME_KEY = stringPreferencesKey("user_name")
    
    private lateinit var dataStore: DataStore<Preferences>
    private var cachedToken: String? = null
    
    fun init(context: Context) {
        dataStore = context.dataStore
        // Load cached token from DataStore
        GlobalScope.launch(Dispatchers.IO) {
            cachedToken = getToken()
        }
    }
    
    suspend fun saveTokens(accessToken: String, refreshToken: String, userId: String, userName: String) {
        cachedToken = accessToken
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN_KEY] = accessToken
            preferences[REFRESH_TOKEN_KEY] = refreshToken
            preferences[USER_ID_KEY] = userId
            preferences[USER_NAME_KEY] = userName
        }
    }
    
    suspend fun getToken(): String? {
        return dataStore.data.map { it[ACCESS_TOKEN_KEY] }.first()
    }

    suspend fun refreshCachedToken() {
        cachedToken = getToken()
    }
    
    fun getCachedToken(): String? {
        return cachedToken
    }
    
    suspend fun getUserId(): String? {
        return dataStore.data.map { it[USER_ID_KEY] }.first()
    }
    
    suspend fun getUserName(): String? {
        return dataStore.data.map { it[USER_NAME_KEY] }.first()
    }
    
    suspend fun clearTokens() {
        cachedToken = null
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
    
    suspend fun isLoggedIn(): Boolean {
        return getToken() != null
    }
}
