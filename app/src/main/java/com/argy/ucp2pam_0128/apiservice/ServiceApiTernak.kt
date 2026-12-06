package com.argy.ucp2pam_0128.apiservice

import com.argy.ucp2pam_0128.modeldata.BaseResponse
import com.argy.ucp2pam_0128.modeldata.HewanDetailResponse
import com.argy.ucp2pam_0128.modeldata.HewanListResponse
import com.argy.ucp2pam_0128.modeldata.LoginRequest
import com.argy.ucp2pam_0128.modeldata.LoginResponse
import com.argy.ucp2pam_0128.modeldata.RegisterRequest
import com.argy.ucp2pam_0128.modeldata.RegisterResponse
import com.argy.ucp2pam_0128.modeldata.RequestHewan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServiceApiTernak {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("hewan")
    suspend fun getSemuaHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(
        @Path("id") id: Int
    ): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun postHewan(
        @Body request: RequestHewan
    ): Response<HewanDetailResponse>

    @PUT("hewan/{id}")
    suspend fun editSatuHewan(
        @Path("id") id: Int,
        @Body request: RequestHewan
    ): Response<HewanDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun hapusSatuHewan(
        @Path("id") id: Int
    ): Response<BaseResponse>
}
