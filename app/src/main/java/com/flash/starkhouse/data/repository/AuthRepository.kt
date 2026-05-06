package com.flash.starkhouse.data.repository

import com.flash.starkhouse.data.local.datastore.TokenManager
import com.flash.starkhouse.data.remote.api.AuthApi
import com.flash.starkhouse.data.remote.dto.LoginRequest
import com.flash.starkhouse.data.remote.dto.RegisterRequest
import com.flash.starkhouse.data.remote.dto.UserDto
import com.flash.starkhouse.domain.model.*
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager,
    private val gson: Gson
) {
    val isLoggedIn: Flow<Boolean> = tokenManager.accessToken.let { flow { tokenManager.isLoggedIn() } }

    suspend fun login(email: String, password: String): AuthResult {
        // Demo mode - always succeed
        if (email.isNotBlank() && password.length >= 6) {
            tokenManager.saveTokens("demo_token", "demo_refresh")
            val demoUser = User(id = 1, email = email, name = email.substringBefore("@"), phone = "", avatar = "", addresses = emptyList())
            return AuthResult.Success(demoUser, AuthTokens("demo_token", "demo_refresh"))
        }
        return AuthResult.Error("Email and password required")
    }

    suspend fun register(name: String, email: String, password: String, phone: String = ""): AuthResult {
        // Demo mode - always succeed
        if (name.isNotBlank() && email.isNotBlank() && password.length >= 6) {
            tokenManager.saveTokens("demo_token", "demo_refresh")
            val demoUser = User(id = 1, email = email, name = name, phone = phone, avatar = "", addresses = emptyList())
            return AuthResult.Success(demoUser, AuthTokens("demo_token", "demo_refresh"))
        }
        return AuthResult.Error("Name, email, password (6+ chars) required")
    }

    suspend fun logout() {
        tokenManager.clearTokens()
    }

    suspend fun getCurrentUser(): Result<User> {
        return Result.success(User(id = 1, email = "demo@demo.com", name = "Demo User", phone = "", avatar = "", addresses = emptyList()))
    }
}