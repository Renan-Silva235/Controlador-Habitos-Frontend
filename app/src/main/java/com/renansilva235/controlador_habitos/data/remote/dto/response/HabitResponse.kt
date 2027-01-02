package com.renansilva235.controlador_habitos.data.remote.dto.response

import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus

data class HabitResponse(
    val id: String,
    val name: String,
    val createdAt: String,
    val archived: Boolean,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastLogStatus: DailyLogStatus? = null
)

data class ArchivedHabitResponse(
    val id: String,
    val name: String,
    val createdAt: String,
    val archivedAt: String,
    val longestStreak: Int = 0,
    val relapseCount: Long = 0
)