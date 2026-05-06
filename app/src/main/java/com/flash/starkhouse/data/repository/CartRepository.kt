package com.flash.starkhouse.data.repository

import com.flash.starkhouse.data.local.database.CartDao
import com.flash.starkhouse.data.local.database.CartItemEntity
import com.flash.starkhouse.domain.model.Cart
import com.flash.starkhouse.domain.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val cartDao: CartDao
) {
    fun getCartItems(): Flow<List<CartItem>> = cartDao.getAllCartItems().map { entities ->
        entities.map { it.toDomain() }
    }

    fun getCart(): Flow<Cart> = cartDao.getAllCartItems().map { entities ->
        val items = entities.map { it.toDomain() }
        Cart(items = items, totalPrice = items.sumOf { it.totalPrice })
    }

    fun getCartItemCount(): Flow<Int> = cartDao.getCartItemCount().map { it ?: 0 }

    suspend fun addToCart(productId: Int, name: String, price: Double, image: String, quantity: Int = 1) {
        val existingItem = cartDao.getCartItem(productId)
        if (existingItem != null) {
            cartDao.updateQuantity(productId, existingItem.quantity + quantity)
        } else {
            cartDao.insertCartItem(
                CartItemEntity(
                    productId = productId,
                    name = name,
                    price = price,
                    image = image,
                    quantity = quantity
                )
            )
        }
    }

    suspend fun updateQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.updateQuantity(productId, quantity)
        }
    }

    suspend fun removeFromCart(productId: Int) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    private fun CartItemEntity.toDomain() = CartItem(
        productId = productId,
        name = name,
        price = price,
        image = image,
        quantity = quantity
    )
}