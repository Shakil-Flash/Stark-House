package com.flash.starkhouse.domain.model

data class Order(
    val id: Int,
    val userId: Int,
    val items: List<OrderItem>,
    val totalAmount: Double,
    val status: OrderStatus,
    val shippingAddress: String,
    val paymentMethod: String,
    val createdAt: String,
    val updatedAt: String
)

data class OrderItem(
    val productId: Int,
    val name: String,
    val price: Double,
    val quantity: Int,
    val image: String = ""
)

enum class OrderStatus {
    PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
}