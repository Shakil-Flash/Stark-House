package com.flash.starkhouse.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flash.starkhouse.domain.model.Address
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.addressDataStore: DataStore<Preferences> by preferencesDataStore(name = "address_prefs")

@Singleton
class AddressManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val ADDRESSES = stringPreferencesKey("addresses")
    }

    fun getAddresses(): Flow<List<Address>> = context.addressDataStore.data.map { prefs ->
        val json = prefs[ADDRESSES] ?: "[]"
        try {
            gson.fromJson(json, object : TypeToken<List<Address>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addAddress(address: Address) {
        val current = getAddresses().first().toMutableList()
        current.add(address)
        context.addressDataStore.edit { prefs ->
            prefs[ADDRESSES] = gson.toJson(current)
        }
    }

    suspend fun updateAddress(address: Address) {
        val current = getAddresses().first().toMutableList()
        val index = current.indexOfFirst { it.id == address.id }
        if (index >= 0) {
            current[index] = address
            context.addressDataStore.edit { prefs ->
                prefs[ADDRESSES] = gson.toJson(current)
            }
        }
    }

    suspend fun deleteAddress(addressId: Int) {
        val current = getAddresses().first().toMutableList()
        current.removeAll { it.id == addressId }
        context.addressDataStore.edit { prefs ->
            prefs[ADDRESSES] = gson.toJson(current)
        }
    }

    suspend fun getNextId(): Int {
        val current = getAddresses().first()
        return if (current.isEmpty()) 1 else (current.maxOf { it.id } + 1)
    }
}