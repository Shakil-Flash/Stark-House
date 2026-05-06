package com.flash.starkhouse.domain.usecase

import com.flash.starkhouse.data.repository.AuthRepository
import com.flash.starkhouse.domain.model.AuthResult
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        if (email.isBlank()) return AuthResult.Error("Email is required")
        if (password.isBlank()) return AuthResult.Error("Password is required")
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return AuthResult.Error("Invalid email format")
        }
        return authRepository.login(email, password)
    }
}

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String, phone: String = ""): AuthResult {
        if (name.isBlank()) return AuthResult.Error("Name is required")
        if (email.isBlank()) return AuthResult.Error("Email is required")
        if (password.isBlank()) return AuthResult.Error("Password is required")
        if (password.length < 6) return AuthResult.Error("Password must be at least 6 characters")
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return AuthResult.Error("Invalid email format")
        }
        return authRepository.register(name, email, password, phone)
    }
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}