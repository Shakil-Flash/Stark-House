package com.flash.starkhouse.data.repository

import com.flash.starkhouse.data.local.database.CartDao
import com.flash.starkhouse.data.remote.api.OrderApi
import com.flash.starkhouse.data.remote.dto.CreateOrderRequest
import com.flash.starkhouse.data.remote.dto.OrderDto
import com.flash.starkhouse.domain.model.Order
import com.flash.starkhouse.domain.model.OrderItem
import com.flash.starkhouse.domain.model.OrderStatus
import javax.inject.Inject
import javax.inject.Singleton

data class OrdersResult(
    val orders: List<Order>,
    val totalPages: Int,
    val currentPage: Int
)

@Singleton
class OrderRepository @Inject constructor(
    private val orderApi: OrderApi,
    private val cartDao: CartDao
) {
    suspend fun getOrders(page: Int = 1): Result<OrdersResult> {
        return try {
            val response = orderApi.getOrders(page)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(OrdersResult(
                    orders = body.orders.map { it.toDomain() },
                    totalPages = body.totalPages,
                    currentPage = body.page
                ))
            } else {
                Result.failure(Exception("Failed to load orders"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrderDetail(orderId: Int): Result<Order> {
        return try {
            val response = orderApi.getOrderDetail(orderId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.order.toDomain())
            } else {
                Result.failure(Exception("Failed to load order"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrder(shippingAddressId: Int, paymentMethod: String): Result<Order> {
        return try {
            val response = orderApi.createOrder(CreateOrderRequest(shippingAddressId, paymentMethod))
            if (response.isSuccessful && response.body() != null) {
                cartDao.clearCart()
                Result.success(response.body()!!.order.toDomain())
            } else {
                Result.failure(Exception("Failed to create order"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelOrder(orderId: Int): Result<Order> {
        return try {
            val response = orderApi.cancelOrder(orderId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.order.toDomain())
            } else {
                Result.failure(Exception("Failed to cancel order"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun OrderDto.toDomain() = Order(
        id = id,
        userId = userId,
        items = items.map { it.toDomain() },
        totalAmount = totalAmount,
        status = OrderStatus.valueOf(status.uppercase()),
        shippingAddress = shippingAddress,
        paymentMethod = paymentMethod,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun com.flash.starkhouse.data.remote.dto.OrderItemDto.toDomain() = OrderItem(
        productId = productId,
        name = name,
        price = price,
        quantity = quantity,
        image = image
    )
}