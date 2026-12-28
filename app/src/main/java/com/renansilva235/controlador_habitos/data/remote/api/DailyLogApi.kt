package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.request.CreateDailyLogRequest
import com.renansilva235.controlador_habitos.data.remote.dto.request.UpdateDailyLogRequest
import com.renansilva235.controlador_habitos.data.remote.dto.response.DailyLogResponse
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import com.renansilva235.controlador_habitos.security.TokenStorage
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface DailyLogApi {
    @POST("/habits/{habitId}/logs")
    suspend fun create(
        @Path("habitId") habitId: String,
        @Body request: CreateDailyLogRequest
    ): DailyLogResponse

    @PUT("/habits/{habitId}/logs/{logId}")
    suspend fun update(
        @Path("habitId") habitId: String,
        @Path("logId") logId: String,
        @Body request: UpdateDailyLogRequest
    ): DailyLogResponse

    @GET("/habits/{habitId}/logs")
    suspend fun listByMonth(
        @Path("habitId") habitId: String,
        @Query("month") month: String
    ): List<DailyLogResponse>

    companion object {
        fun create(tokenStorage: TokenStorage): DailyLogApi {
            return RetrofitInstance.createAuthenticated(tokenStorage).create(DailyLogApi::class.java)
        }
    }
}