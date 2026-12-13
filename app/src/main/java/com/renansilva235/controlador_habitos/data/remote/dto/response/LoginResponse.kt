package com.renansilva235.controlador_habitos.data.remote.dto.response


data class LoginResponse(
    val accessToken: String,
    val refreshToken: String
)