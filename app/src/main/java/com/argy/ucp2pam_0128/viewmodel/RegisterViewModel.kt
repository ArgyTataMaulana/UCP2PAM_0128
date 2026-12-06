package com.argy.ucp2pam_0128.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.argy.ucp2pam_0128.modeldata.RegisterRequest
import com.argy.ucp2pam_0128.modeldata.parseApiError
import com.argy.ucp2pam_0128.repositori.RepositoryAuth
import java.io.IOException

class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateUsername(value: String) {
        username = value
        errorMessage = null
    }

    fun updateEmail(value: String) {
        email = value
        errorMessage = null
    }

    fun updatePassword(value: String) {
        password = value
        errorMessage = null
    }

    private fun validasiInput(): String? {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()
        return when {
            cleanUsername.length < 3 -> "Username minimal 3 karakter"
            cleanUsername.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }

    suspend fun register(): Boolean {
        val pesanValidasi = validasiInput()
        if (pesanValidasi != null) {
            errorMessage = pesanValidasi
            return false
        }

        isLoading = true
        errorMessage = null
        return try {
            val response = repositoryAuth.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                true
            } else {
                errorMessage = parseApiError(
                    response.errorBody()?.string(),
                    "Registrasi gagal (HTTP ${response.code()})"
                )
                false
            }
        } catch (_: IOException) {
            errorMessage = "Tidak dapat terhubung ke server. Pastikan backend aktif."
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Terjadi kesalahan saat registrasi"
            false
        } finally {
            isLoading = false
        }
    }
}
