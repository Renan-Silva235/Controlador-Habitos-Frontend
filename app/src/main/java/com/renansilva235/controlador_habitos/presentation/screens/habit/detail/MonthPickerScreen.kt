package com.renansilva235.controlador_habitos.presentation.screens.habit.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.utils.localization.DateFormatter
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthPickerScreen(
    firstMonth: YearMonth,
    selectedMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val locale = LocalConfiguration.current.locales[0]
    val months = generateSequence(firstMonth) { it.plusMonths(1) }
        .takeWhile { !it.isAfter(YearMonth.now()) }
        .toList()

    Scaffold(
        containerColor = colorResource(R.color.background)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BackButton(onClick = onBack)
            }

            item {
                Text(
                    text = stringResource(R.string.month_picker_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorResource(R.color.second)
                )
            }

            item {
                Text(
                    text = selectedMonth.year.toString(),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.second)
                )
            }

            item {
                Text(
                    text = stringResource(
                        R.string.month_picker_history_since,
                        DateFormatter.monthAndYear(firstMonth, locale)
                    ),
                    fontSize = 13.sp,
                    color = colorResource(R.color.text_secondary)
                )
            }

            items(months) { month ->
                MonthOption(
                    month = month,
                    locale = locale,
                    isSelected = month == selectedMonth,
                    onClick = { onMonthSelected(month) }
                )
            }

            item {
                Text(
                    text = stringResource(R.string.month_picker_future_unavailable),
                    fontSize = 13.sp,
                    color = colorResource(R.color.text_secondary)
                )
            }
        }
    }
}

@Composable
private fun MonthOption(
    month: YearMonth,
    locale: Locale,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) {
                    colorResource(R.color.status_calm_text)
                } else {
                    colorResource(R.color.backgroundBannerColor)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                .replaceFirstChar { it.titlecase(locale) } + " " + month.year,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) {
                Color.White
            } else {
                colorResource(R.color.status_calm_text)
            }
        )
    }
}