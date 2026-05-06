package com.flash.starkhouse.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(name = "favorites_prefs")

@Singleton
class FavoritesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val FAVORITES = stringPreferencesKey("favorites")
    }

    fun getFavoriteIds(): Flow<Set<Int>> = context.favoritesDataStore.data.map { prefs ->
        prefs[FAVORITES]?.split(",")?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()
    }

    suspend fun toggleFavorite(productId: Int): Boolean {
        val current = getFavoriteIds().first().toMutableSet()
        val isFavorite = if (current.contains(productId)) {
            current.remove(productId)
            false
        } else {
            current.add(productId)
            true
        }
        context.favoritesDataStore.edit { prefs ->
            prefs[FAVORITES] = current.joinToString(",")
        }
        return isFavorite
    }

    suspend fun removeFavorite(productId: Int) {
        val current = getFavoriteIds().first().toMutableSet()
        current.remove(productId)
        context.favoritesDataStore.edit { prefs ->
            prefs[FAVORITES] = current.joinToString(",")
        }
    }
}