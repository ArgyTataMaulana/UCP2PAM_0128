package com.argy.ucp2pam_0128.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.util.Locale

@Serializable
data class DataHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class RequestHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

@Serializable
data class HewanListResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = emptyList()
)

@Serializable
data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan? = null
)

@Serializable
data class BaseResponse(
    val success: Boolean = false,
    val message: String = ""
)

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

fun DetailHewan.toRequestHewan(): RequestHewan = RequestHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.trim().toIntOrNull() ?: 0,
    status = status.ifBlank { "tersedia" }
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailHewan = this.toDetailHewan(),
    isEntryValid = isEntryValid
)

fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.orEmpty(),
    harga = harga.toString(),
    status = status
)

fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(harga)}"
}
