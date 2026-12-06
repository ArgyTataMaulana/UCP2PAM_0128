package com.argy.ucp2pam_0128.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class DataUser(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

@Serializable
data class RegisterResponse(
    val message: String = "",
    val data: DataUser? = null
)

@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: DataUser? = null
)

@Serializable
data class ValidationErrorItem(
    val msg: String = "",
    val path: String = ""
)

@Serializable
data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

private val errorJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

fun parseApiError(errorBody: String?, fallback: String): String {
    if (errorBody.isNullOrBlank()) return fallback
    return try {
        val parsed = errorJson.decodeFromString<ApiErrorResponse>(errorBody)
        when {
            !parsed.message.isNullOrBlank() -> parsed.message
            !parsed.errors.isNullOrEmpty() -> parsed.errors.first().msg.ifBlank { fallback }
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
