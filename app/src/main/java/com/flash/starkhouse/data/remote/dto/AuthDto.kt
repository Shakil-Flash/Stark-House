package com.flash.starkhouse.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserDto(
    val id: Int,
    val email: String,
    val name: String,
    val password: String?,
    val phone: String?,
    val avatar: String?,
    val creationAt: String?,
    val updatedAt: String?
)

data class ProductDto(
    val id: Int,
    val title: String?,
    val description: String?,
    val price: Any,
    val images: List<String>?,
    val category: CategoryDto?,
    val creationAt: String?,
    val updatedAt: String?
)

data class CategoryDto(
    val id: Int,
    val name: String?,
    val image: String?
)