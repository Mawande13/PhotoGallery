package com.csiq6823.photogallery

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// One DataStore per file name, created lazily. The delegate guarantees a single instance.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesRepository private constructor(private val context: Context) {

    companion object {
        private val SEARCH_QUERY_KEY = stringPreferencesKey("search_query")
        private var INSTANCE: PreferencesRepository? = null

        fun initialize(context: Context) {
            if (INSTANCE == null) {
                INSTANCE = PreferencesRepository(context.applicationContext)
            }
        }

        fun get(): PreferencesRepository {
            return INSTANCE
                ?: throw IllegalStateException("PreferencesRepository must be initialized")
        }
    }

    // Read the saved query as a Flow: emits now, and again every time it changes.
    val storedQuery: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SEARCH_QUERY_KEY] ?: ""
    }

    // Write (or clear) the query. Runs off the main thread inside DataStore.
    suspend fun setStoredQuery(query: String) {
        context.dataStore.edit { preferences ->
            if (query.isEmpty()) {
                preferences.remove(SEARCH_QUERY_KEY)
            } else {
                preferences[SEARCH_QUERY_KEY] = query
            }
        }
    }
}
