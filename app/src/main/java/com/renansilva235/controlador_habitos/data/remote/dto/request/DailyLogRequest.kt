package com.renansilva235.controlador_habitos.data.remote.dto.request

import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus

data class CreateDailyLogRequest(
    val date: String,
    val status: DailyLogStatus
)

data class UpdateDailyLogRequest(
    val status: DailyLogStatus
)