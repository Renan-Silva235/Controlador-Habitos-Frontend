package com.renansilva235.controlador_habitos.presentation.screens.habit.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R

@Composable
fun CalendarMonthHeader(
    title: String,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTitleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "‹",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = if (canGoPrevious) {
                colorResource(R.color.status_calm_text)
            } else {
                colorResource(R.color.calendar_arrow_disabled)
            },
            modifier = Modifier.clickable(enabled = canGoPrevious, onClick = onPrevious)
        )
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.second),
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onTitleClick)
        )
        Spacer(modifier = Modifier.width(24.dp))
        Text(
            text = "›",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = if (canGoNext) {
                colorResource(R.color.status_calm_text)
            } else {
                colorResource(R.color.calendar_arrow_disabled)
            },
            modifier = Modifier.clickable(enabled = canGoNext, onClick = onNext)
        )
    }
}