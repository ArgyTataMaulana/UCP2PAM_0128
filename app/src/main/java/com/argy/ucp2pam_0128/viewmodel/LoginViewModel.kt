package com.argy.ucp2pam_0128.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.argy.ucp2pam_0128.modeldata.LoginRequest
import com.argy.ucp2pam_0128.modeldata.parseApiError
import com.argy.ucp2pam_0128.repositori.RepositoryAuth
import com.argy.ucp2pam_0128.repositori.TokenManager
import java.io.IOException

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val tokenManager: TokenManager
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateEmail(value: String) {
        email = value
        errorMessage = null
    }

    fun updatePassword(value: String) {
        password = value
        errorMessage = null
    }

    suspend fun login(): Boolean {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            errorMessage = "Email dan password wajib diisi"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            errorMessage = "Format email tidak valid"
            return false
        }

        isLoading = true
        errorMessage = null
        return try {
            val response = repositoryAuth.login(LoginRequest(cleanEmail, password))
            val body = response.body()
            if (response.isSuccessful && body != null && body.token.isNotBlank()) {
                tokenManager.saveSession(
                    token = body.token,
                    username = body.user?.username.orEmpty(),
                    email = cleanEmail
                )
                true
            } else {
                errorMessage = parseApiError(
                    response.errorBody()?.string(),
                    "Login gagal (HTTP ${response.code()})"
                )
                false
            }
        } catch (_: IOException) {
            errorMessage = "Tidak dapat terhubung ke server. Pastikan backend aktif."
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Terjadi kesalahan saat login"
            false
        } finally {
            isLoading = false
        }
    }
}
