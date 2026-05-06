package com.flash.starkhouse.domain.model

data class User(
    val id: Int,
    val email: String,
    val name: String,
    val phone: String = "",
    val avatar: String = "",
    val addresses: List<Address> = emptyList()
)

data class Address(
    val id: Int,
    val street: String,
    val city: String,
    val state: String,
    val zipCode: String,
    val country: String = "USA",
    val isDefault: Boolean = false
)

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String
)

sealed class AuthResult {
    data class Success(val user: User, val tokens: AuthTokens) : AuthResult()
    data class Error(val message: String) : AuthResult()
}