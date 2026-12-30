package com.renansilva235.controlador_habitos.presentation.screens.statistics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.dto.response.MonthStatisticsResponse
import java.time.YearMonth
import java.time.format.TextStyle

@Composable
fun MonthlyEvolutionChart(
    months: List<MonthStatisticsResponse>,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val maxTotal = maxOf(
        1L,
        months.maxOfOrNull { it.calmCount + it.struggleCount + it.relapseCount } ?: 1L
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .height(172.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        months.forEach { month ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .width(36.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((month.relapseCount.toFloat() / maxTotal * 140f).dp)
                            .background(colorResource(R.color.chart_relapse))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((month.struggleCount.toFloat() / maxTotal * 140f).dp)
                            .background(colorResource(R.color.chart_struggle))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((month.calmCount.toFloat() / maxTotal * 140f).dp)
                            .background(colorResource(R.color.status_calm_text))
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = YearMonth.parse(month.month).month
                        .getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                        .replaceFirstChar { it.titlecase(locale) },
                    fontSize = 11.sp,
                    color = colorResource(R.color.text_secondary)
                )
            }
        }
    }
}