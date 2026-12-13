package com.renansilva235.controlador_habitos.data.remote.dto.request

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class VerifyEmailRequest(
    val email: String,
    val code: String
)
data class ResendCodeRequest(
    val email: String,
)