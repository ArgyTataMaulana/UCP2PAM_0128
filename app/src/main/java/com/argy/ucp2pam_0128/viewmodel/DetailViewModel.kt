package com.argy.ucp2pam_0128.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.ucp2pam_0128.modeldata.DataHewan
import com.argy.ucp2pam_0128.modeldata.parseApiError
import com.argy.ucp2pam_0128.repositori.RepositoryDataHewan
import com.argy.ucp2pam_0128.repositori.TokenManager
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val pesan: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataHewan: RepositoryDataHewan,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                val response = repositoryDataHewan.getSatuHewan(idHewan)
                val data = response.body()?.data
                when {
                    response.code() == 401 || response.code() == 403 -> {
                        tokenManager.clearSession()
                        isSessionExpired = true
                        StatusUIDetail.Error("Sesi berakhir. Silakan login kembali.")
                    }
                    response.isSuccessful && data != null -> StatusUIDetail.Success(data)
                    else -> StatusUIDetail.Error(
                        parseApiError(
                            response.errorBody()?.string(),
                            "Data hewan tidak ditemukan"
                        )
                    )
                }
            } catch (_: IOException) {
                StatusUIDetail.Error("Tidak dapat terhubung ke server.")
            } catch (e: Exception) {
                StatusUIDetail.Error(e.message ?: "Gagal memuat detail hewan")
            }
        }
    }

    suspend fun hapusSatuHewan(): Boolean {
        errorMessage = null
        return try {
            val response = repositoryDataHewan.hapusSatuHewan(idHewan)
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
                        "Gagal menghapus data (HTTP ${response.code()})"
                    )
                    false
                }
            }
        } catch (_: IOException) {
            errorMessage = "Tidak dapat terhubung ke server."
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Gagal menghapus data hewan"
            false
        }
    }
}
