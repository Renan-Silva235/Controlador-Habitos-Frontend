package com.renansilva235.controlador_habitos.data.remote.api

import com.renansilva235.controlador_habitos.data.remote.dto.request.CreateHabitRequest
import com.renansilva235.controlador_habitos.data.remote.dto.request.UpdateHabitRequest
import com.renansilva235.controlador_habitos.data.remote.dto.response.ArchivedHabitResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.retrofit.RetrofitInstance
import com.renansilva235.controlador_habitos.security.TokenStorage
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface HabitApi {
    @POST("/habits")
    suspend fun create(@Body request: CreateHabitRequest): HabitResponse

    @GET("/habits")
    suspend fun list(@Query("sort") sort: String? = null): List<HabitResponse>

    @GET("/habits/{id}")
    suspend fun findById(@Path("id") id: String): HabitResponse

    @PUT("/habits/{id}")
    suspend fun update(@Path("id") id: String, @Body request: UpdateHabitRequest): HabitResponse

    @POST("/habits/{id}/archive")
    suspend fun archive(@Path("id") id: String): HabitResponse

    @POST("/habits/{id}/restore")
    suspend fun restore(@Path("id") id: String): HabitResponse

    @GET("/habits/archived")
    suspend fun listArchived(): List<ArchivedHabitResponse>

    companion object {
        fun create(tokenStorage: TokenStorage): HabitApi {
            return RetrofitInstance.createAuthenticated(tokenStorage).create(HabitApi::class.java)
        }
    }
}