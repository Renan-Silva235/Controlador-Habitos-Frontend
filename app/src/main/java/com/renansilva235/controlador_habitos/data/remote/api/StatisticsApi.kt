package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.response.MonthStatisticsResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.StatisticsSummaryResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.WeekStatisticsResponse
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import com.renansilva235.controlador_habitos.security.TokenStorage
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StatisticsApi {
    @GET("/habits/{habitId}/statistics/summary")
    suspend fun summary(@Path("habitId") habitId: String): StatisticsSummaryResponse

    @GET("/habits/{habitId}/statistics/weekly")
    suspend fun weekly(
        @Path("habitId") habitId: String,
        @Query("month") month: String
    ): List<WeekStatisticsResponse>

    @GET("/habits/{habitId}/statistics/monthly")
    suspend fun monthly(@Path("habitId") habitId: String): List<MonthStatisticsResponse>

    companion object {
        fun create(tokenStorage: TokenStorage): StatisticsApi {
            return RetrofitInstance.createAuthenticated(tokenStorage).create(StatisticsApi::class.java)
        }
    }
}