package com.flash.starkhouse.data.remote.api

import com.flash.starkhouse.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ProductApi {
    @GET("products")
    suspend fun getProducts(
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 20
    ): Response<List<ProductDto>>

    @GET("products/{id}")
    suspend fun getProductDetail(@Path("id") id: String): Response<ProductDto>

    @GET("categories")
    suspend fun getCategories(): Response<List<CategoryDto>>
}