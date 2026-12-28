package com.renansilva235.controlador_habitos.presentation.screens.habit.components

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus

@Composable
fun CalendarDayCell(
    day: Int,
    status: DailyLogStatus?,
    isToday: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(
                color = when (status) {
                    DailyLogStatus.TRANQUILO -> colorResource(R.color.backgroundBannerColor)
                    DailyLogStatus.DIFICULDADE -> colorResource(R.color.status_struggle_background)
                    DailyLogStatus.RECAIDA -> colorResource(R.color.status_relapse_background)
                    null -> Color.Transparent
                },
                shape = shape
            )
            .then(
                if (isToday) {
                    Modifier.border(1.5.dp, colorResource(R.color.status_calm_text), shape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = !isDisabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDisabled) {
                colorResource(R.color.calendar_future_text)
            } else {
                colorResource(R.color.second)
            }
        )
    }
}