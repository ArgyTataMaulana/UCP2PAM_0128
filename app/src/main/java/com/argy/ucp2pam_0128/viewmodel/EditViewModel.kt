package com.argy.ucp2pam_0128.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.ucp2pam_0128.modeldata.DetailHewan
import com.argy.ucp2pam_0128.modeldata.UIStateHewan
import com.argy.ucp2pam_0128.modeldata.parseApiError
import com.argy.ucp2pam_0128.modeldata.toRequestHewan
import com.argy.ucp2pam_0128.modeldata.toUiStateHewan
import com.argy.ucp2pam_0128.repositori.RepositoryDataHewan
import com.argy.ucp2pam_0128.repositori.TokenManager
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import java.io.IOException

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    init {
        loadHewan()
    }

    private fun loadHewan() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = repositoryDataHewan.getSatuHewan(idHewan)
                val data = response.body()?.data
                when {
                    response.code() == 401 || response.code() == 403 -> {
                        tokenManager.clearSession()
                        isSessionExpired = true
                        errorMessage = "Sesi berakhir. Silakan login kembali."
                    }
                    response.isSuccessful && data != null -> {
                        uiStateHewan = data.toUiStateHewan(isEntryValid = true)
                    }
                    else -> {
                        errorMessage = parseApiError(
                            response.errorBody()?.string(),
                            "Gagal memuat data hewan"
                        )
                    }
                }
            } catch (_: IOException) {
                errorMessage = "Tidak dapat terhubung ke server."
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal memuat data hewan"
            } finally {
                isLoading = false
            }
        }
    }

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

    suspend fun editSatuHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Nama, jenis, dan harga (lebih dari 0) wajib diisi."
            return false
        }

        isLoading = true
        errorMessage = null
        return try {
            val response = repositoryDataHewan.editSatuHewan(
                id = idHewan,
                request = uiStateHewan.detailHewan.toRequestHewan()
            )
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
                        "Gagal memperbarui data (HTTP ${response.code()})"
                    )
                    false
                }
            }
        } catch (_: IOException) {
            errorMessage = "Tidak dapat terhubung ke server."
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Terjadi kesalahan saat memperbarui data"
            false
        } finally {
            isLoading = false
        }
    }
}
