package com.flash.starkhouse.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flash.starkhouse.data.local.database.CartItemEntity
import com.flash.starkhouse.domain.model.Order
import com.flash.starkhouse.domain.model.OrderItem
import com.flash.starkhouse.domain.model.OrderStatus
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.orderDataStore: DataStore<Preferences> by preferencesDataStore(name = "order_prefs")

@Singleton
class OrderManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val ORDERS = stringPreferencesKey("orders")
    }

    fun getOrders(): Flow<List<Order>> = context.orderDataStore.data.map { prefs ->
        val json = prefs[ORDERS] ?: "[]"
        try {
            gson.fromJson(json, object : TypeToken<List<Order>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createOrder(
        items: List<CartItemEntity>,
        total: Double,
        addressId: Int,
        paymentMethod: String
    ) {
        val current = getOrders().first().toMutableList()
        val orderId = if (current.isEmpty()) 1 else (current.maxOf { it.id } + 1)
        val timestamp = System.currentTimeMillis().toString()
        val newOrder = Order(
            id = orderId,
            userId = 1,
            items = items.map { it.toOrderItem() },
            totalAmount = total,
            status = OrderStatus.PROCESSING,
            shippingAddress = addressId.toString(),
            paymentMethod = paymentMethod,
            createdAt = timestamp,
            updatedAt = timestamp
        )
        current.add(0, newOrder)
        context.orderDataStore.edit { prefs ->
            prefs[ORDERS] = gson.toJson(current)
        }
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        val current = getOrders().first().toMutableList()
        val index = current.indexOfFirst { it.id == orderId }
        if (index >= 0) {
            val newStatus = try { OrderStatus.valueOf(status) } catch (e: Exception) { OrderStatus.PROCESSING }
            current[index] = current[index].copy(status = newStatus)
            context.orderDataStore.edit { prefs ->
                prefs[ORDERS] = gson.toJson(current)
            }
        }
    }

    private fun CartItemEntity.toOrderItem() = OrderItem(
        productId = productId,
        name = name,
        price = price,
        quantity = quantity,
        image = image
    )
}