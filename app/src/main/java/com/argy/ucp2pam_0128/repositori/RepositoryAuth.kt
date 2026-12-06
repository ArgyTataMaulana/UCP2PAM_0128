package com.argy.ucp2pam_0128.repositori

import com.argy.ucp2pam_0128.apiservice.ServiceApiTernak
import com.argy.ucp2pam_0128.modeldata.LoginRequest
import com.argy.ucp2pam_0128.modeldata.LoginResponse
import com.argy.ucp2pam_0128.modeldata.RegisterRequest
import com.argy.ucp2pam_0128.modeldata.RegisterResponse
import retrofit2.Response

interface RepositoryAuth {
    suspend fun login(request: LoginRequest): Response<LoginResponse>
    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryAuth {

    override suspend fun login(request: LoginRequest): Response<LoginResponse> =
        serviceApiTernak.login(request)

    override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
        serviceApiTernak.register(request)
}
