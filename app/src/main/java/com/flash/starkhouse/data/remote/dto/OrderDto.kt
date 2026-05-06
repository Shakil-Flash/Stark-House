package com.flash.starkhouse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class OrderDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val items: List<OrderItemDto>,
    @SerializedName("total_amount") val totalAmount: Double,
    val status: String,
    @SerializedName("shipping_address") val shippingAddress: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String
)

data class OrderItemDto(
    @SerializedName("product_id") val productId: Int,
    val name: String,
    val price: Double,
    val quantity: Int,
    val image: String
)

data class CreateOrderRequest(
    @SerializedName("shipping_address_id") val shippingAddressId: Int,
    @SerializedName("payment_method") val paymentMethod: String
)

data class OrdersResponse(
    val orders: List<OrderDto>,
    val total: Int,
    val page: Int,
    @SerializedName("total_pages") val totalPages: Int
)

data class OrderResponse(
    val order: OrderDto
)