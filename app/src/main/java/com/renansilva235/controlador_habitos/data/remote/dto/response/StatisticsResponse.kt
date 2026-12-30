package com.renansilva235.controlador_habitos.data.remote.dto.response

data class StatisticsSummaryResponse(
    val currentStreak: Int,
    val longestStreak: Int,
    val calmCount: Long,
    val struggleCount: Long,
    val relapseCount: Long
)

data class WeekStatisticsResponse(
    val startDate: String,
    val endDate: String,
    val calmCount: Long,
    val struggleCount: Long,
    val relapseCount: Long
)

data class MonthStatisticsResponse(
    val month: String,
    val calmCount: Long,
    val struggleCount: Long,
    val relapseCount: Long
)