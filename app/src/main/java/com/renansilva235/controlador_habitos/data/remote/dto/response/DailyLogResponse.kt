package com.renansilva235.controlador_habitos.data.remote.dto.response

import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus

data class DailyLogResponse(
    val id: String,
    val date: String,
    val status: DailyLogStatus
)