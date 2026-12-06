package com.argy.ucp2pam_0128.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.ucp2pam_0128.modeldata.DataHewan
import com.argy.ucp2pam_0128.modeldata.parseApiError
import com.argy.ucp2pam_0128.repositori.RepositoryDataHewan
import com.argy.ucp2pam_0128.repositori.TokenManager
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = emptyList()) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryDataHewan: RepositoryDataHewan,
    private val tokenManager: TokenManager
) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf("semua")
        private set

    var isSessionExpired by mutableStateOf(false)
        private set

    val username: String
        get() = tokenManager.getUsername()

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            statusUiHewan = try {
                val response = repositoryDataHewan.getSemuaHewan()
                when {
                    response.code() == 401 || response.code() == 403 -> {
                        tokenManager.clearSession()
                        isSessionExpired = true
                        StatusUiHewan.Error(
                            parseApiError(
                                response.errorBody()?.string(),
                                "Sesi telah berakhir. Silakan login kembali."
                            )
                        )
                    }
                    response.isSuccessful -> {
                        StatusUiHewan.Success(response.body()?.data.orEmpty())
                    }
                    else -> {
                        StatusUiHewan.Error(
                            parseApiError(
                                response.errorBody()?.string(),
                                "Gagal memuat data (HTTP ${response.code()})"
                            )
                        )
                    }
                }
            } catch (_: IOException) {
                StatusUiHewan.Error("Tidak dapat terhubung ke server. Periksa koneksi backend.")
            } catch (e: Exception) {
                StatusUiHewan.Error(e.message ?: "Terjadi kesalahan saat memuat data")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun updateStatusFilter(status: String) {
        selectedStatus = status
    }

    fun getFilteredHewan(list: List<DataHewan>): List<DataHewan> {
        val keyword = searchQuery.trim().lowercase()
        return list.filter { item ->
            val cocokStatus = selectedStatus == "semua" ||
                item.status.equals(selectedStatus, ignoreCase = true)
            val cocokSearch = keyword.isEmpty() ||
                item.nama.lowercase().contains(keyword) ||
                item.jenis.lowercase().contains(keyword)
            cocokStatus && cocokSearch
        }
    }

    fun logout() {
        tokenManager.clearSession()
    }
}
