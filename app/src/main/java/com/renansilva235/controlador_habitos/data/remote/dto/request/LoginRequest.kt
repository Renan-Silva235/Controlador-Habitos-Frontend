package com.renansilva235.controlador_habitos.data.remote.dto.request


data class LoginRequest(
    val email: String,
    val password: String,
    val deviceName: String,
    val notificationToken: String
)