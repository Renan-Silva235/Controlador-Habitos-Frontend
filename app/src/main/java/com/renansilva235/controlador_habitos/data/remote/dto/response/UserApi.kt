package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.response.UserResponse
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import com.renansilva235.controlador_habitos.security.TokenStorage
import retrofit2.http.GET

interface UserApi {
    @GET("/user/me")
    suspend fun me(): UserResponse

    companion object {
        fun create(tokenStorage: TokenStorage): UserApi {
            return RetrofitInstance.createAuthenticated(tokenStorage).create(UserApi::class.java)
        }
    }
}