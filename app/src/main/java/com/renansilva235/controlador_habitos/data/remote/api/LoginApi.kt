package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.request.LoginRequest
import com.renansilva235.controlador_habitos.data.remote.dto.response.LoginResponse
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginApi {
    @POST("/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    companion object {
        val instance = RetrofitInstance.retrofit.create(LoginApi::class.java)
    }
}