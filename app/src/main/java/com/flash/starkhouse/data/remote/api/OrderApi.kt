package com.flash.starkhouse.data.remote.api

import com.flash.starkhouse.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface OrderApi {
    @GET("orders")
    suspend fun getOrders(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<OrdersResponse>

    @GET("orders/{id}")
    suspend fun getOrderDetail(@Path("id") orderId: Int): Response<OrderResponse>

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<OrderResponse>

    @PUT("orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") orderId: Int): Response<OrderResponse>
}