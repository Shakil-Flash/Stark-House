package com.flash.starkhouse.domain.model

data class CartItem(
    val productId: Int,
    val name: String,
    val price: Double,
    val image: String,
    val quantity: Int
) {
    val totalPrice: Double get() = price * quantity
}

data class Cart(
    val items: List<CartItem>,
    val totalPrice: Double
)