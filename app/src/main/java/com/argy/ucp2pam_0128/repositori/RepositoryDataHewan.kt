package com.argy.ucp2pam_0128.repositori

import com.argy.ucp2pam_0128.apiservice.ServiceApiTernak
import com.argy.ucp2pam_0128.modeldata.BaseResponse
import com.argy.ucp2pam_0128.modeldata.HewanDetailResponse
import com.argy.ucp2pam_0128.modeldata.HewanListResponse
import com.argy.ucp2pam_0128.modeldata.RequestHewan
import retrofit2.Response

interface RepositoryDataHewan {
    suspend fun getSemuaHewan(): Response<HewanListResponse>
    suspend fun getSatuHewan(id: Int): Response<HewanDetailResponse>
    suspend fun postHewan(request: RequestHewan): Response<HewanDetailResponse>
    suspend fun editSatuHewan(id: Int, request: RequestHewan): Response<HewanDetailResponse>
    suspend fun hapusSatuHewan(id: Int): Response<BaseResponse>
}

class JaringanRepositoryDataHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryDataHewan {

    override suspend fun getSemuaHewan(): Response<HewanListResponse> =
        serviceApiTernak.getSemuaHewan()

    override suspend fun getSatuHewan(id: Int): Response<HewanDetailResponse> =
        serviceApiTernak.getSatuHewan(id)

    override suspend fun postHewan(request: RequestHewan): Response<HewanDetailResponse> =
        serviceApiTernak.postHewan(request)

    override suspend fun editSatuHewan(
        id: Int,
        request: RequestHewan
    ): Response<HewanDetailResponse> =
        serviceApiTernak.editSatuHewan(id, request)

    override suspend fun hapusSatuHewan(id: Int): Response<BaseResponse> =
        serviceApiTernak.hapusSatuHewan(id)
}
