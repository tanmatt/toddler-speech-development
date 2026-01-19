package com.example.toddlerspeechdevelopment.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {
    private val AGE_KEY = intPreferencesKey("child_age")

    val childAge: Flow<Int?> = context.dataStore.data
        .map { preferences ->
            preferences[AGE_KEY]
        }

    suspend fun saveChildAge(age: Int) {
        context.dataStore.edit { preferences ->
            preferences[AGE_KEY] = age
        }
    }
}
