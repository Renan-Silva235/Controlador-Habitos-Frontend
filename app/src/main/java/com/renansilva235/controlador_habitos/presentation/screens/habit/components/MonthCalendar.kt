package com.renansilva235.controlador_habitos.presentation.screens.habit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.dto.response.DailyLogResponse
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

@Composable
fun MonthCalendar(
    month: YearMonth,
    firstDate: LocalDate,
    logs: List<DailyLogResponse>,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTitleClick: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val today = LocalDate.now()
    val leadingBlanks = month.atDay(1).dayOfWeek.value % 7
    val weeks = (leadingBlanks + month.lengthOfMonth() + 6) / 7

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        CalendarMonthHeader(
            title = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                .replaceFirstChar { it.titlecase(locale) } + " " + month.year,
            canGoPrevious = canGoPrevious,
            canGoNext = canGoNext,
            onPrevious = onPrevious,
            onNext = onNext,
            onTitleClick = onTitleClick
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (index in 0..6) {
                Text(
                    text = DayOfWeek.SUNDAY.plus(index.toLong())
                        .getDisplayName(TextStyle.NARROW, locale),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorResource(R.color.text_secondary),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (week in 0 until weeks) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (column in 0..6) {
                        val day = week * 7 + column - leadingBlanks + 1
                        if (day in 1..month.lengthOfMonth()) {
                            val date = month.atDay(day)
                            CalendarDayCell(
                                day = day,
                                status = logs.firstOrNull { it.date == date.toString() }?.status,
                                isToday = date == today,
                                isDisabled = date.isAfter(today) || date.isBefore(firstDate),
                                onClick = { onDayClick(date) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}