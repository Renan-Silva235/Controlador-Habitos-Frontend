package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.request.RefreshTokenRequest
import com.renansilva235.controlador_habitos.data.remote.dto.response.LoginResponse
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshApi {
    @POST("/auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): LoginResponse

    companion object {
        val instance = RetrofitInstance.retrofit.create(RefreshApi::class.java)
    }
}