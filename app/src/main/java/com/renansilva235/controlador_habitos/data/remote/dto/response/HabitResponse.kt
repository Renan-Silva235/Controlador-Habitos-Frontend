package com.renansilva235.controlador_habitos.data.remote.dto.response

data class HabitResponse(
    val id: String,
    val name: String,
    val createdAt: String,
    val archived: Boolean
)

data class ArchivedHabitResponse(
    val id: String,
    val name: String,
    val createdAt: String,
    val archivedAt: String
)