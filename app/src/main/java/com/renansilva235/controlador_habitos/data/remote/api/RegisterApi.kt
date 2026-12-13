package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.response.ApiResponse
import com.renansilva235.controlador_habitos.data.remote.dto.request.RegisterRequest
import com.renansilva235.controlador_habitos.data.remote.dto.request.ResendCodeRequest
import com.renansilva235.controlador_habitos.data.remote.dto.request.VerifyEmailRequest
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import retrofit2.http.Body
import retrofit2.http.POST

interface RegisterApi {
    @POST("/user/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse

    @POST("/auth/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): ApiResponse

    @POST("/auth/resend-code")
    suspend fun resendCode(@Body request: ResendCodeRequest): Unit
    companion object {
        val instance = RetrofitInstance.retrofit.create(RegisterApi::class.java)
    }


}