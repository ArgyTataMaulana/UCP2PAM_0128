package com.argy.ucp2pam_0128.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.argy.ucp2pam_0128.modeldata.DetailHewan
import com.argy.ucp2pam_0128.modeldata.UIStateHewan
import com.argy.ucp2pam_0128.modeldata.parseApiError
import com.argy.ucp2pam_0128.modeldata.toRequestHewan
import com.argy.ucp2pam_0128.repositori.RepositoryDataHewan
import com.argy.ucp2pam_0128.repositori.TokenManager
import java.io.IOException

class EntryViewModel(
    private val repositoryDataHewan: RepositoryDataHewan,
    private val tokenManager: TokenManager
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        val hargaValid = (uiState.harga.trim().toIntOrNull() ?: 0) > 0
        return uiState.nama.isNotBlank() && uiState.jenis.isNotBlank() && hargaValid
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
        errorMessage = null
    }

    suspend fun addHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Nama, jenis, dan harga (lebih dari 0) wajib diisi."
            return false
        }

        isLoading = true
        errorMessage = null
        return try {
            val response = repositoryDataHewan.postHewan(uiStateHewan.detailHewan.toRequestHewan())
            when {
                response.code() == 401 || response.code() == 403 -> {
                    tokenManager.clearSession()
                    isSessionExpired = true
                    errorMessage = "Sesi berakhir. Silakan login kembali."
                    false
                }
                response.isSuccessful -> true
                else -> {
                    errorMessage = parseApiError(
                        response.errorBody()?.string(),
                        "Data gagal disimpan (HTTP ${response.code()})"
                    )
                    false
                }
            }
        } catch (_: IOException) {
            errorMessage = "Tidak dapat terhubung ke server. Periksa koneksi backend."
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Terjadi kesalahan saat menyimpan data"
            false
        } finally {
            isLoading = false
        }
    }
}
