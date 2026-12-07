package com.renansilva235.controlador_habitos.data.remote.dto

data class ApiResponse(
    val success: Boolean,
    val code: String,
    val data: Any? = null
)
