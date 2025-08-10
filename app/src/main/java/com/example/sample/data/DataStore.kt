package com.example.sample.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

object DataStore {
    val Context.dataStore by preferencesDataStore(name = "userlocal")

    // Save data
    suspend fun saveUserName(context: Context, key:String, name:String) {
        context.dataStore.edit { preferences  ->
            val USER_KEY = stringPreferencesKey(key)
            preferences[USER_KEY] = name
        }
    }

    fun getUserName(context: Context,key:String) = context.dataStore.data
        .map { preferences ->
            val USER_KEY = stringPreferencesKey(key)
            preferences[USER_KEY] ?: "Guest"
        }

}