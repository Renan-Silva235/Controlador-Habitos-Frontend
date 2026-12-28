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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.dto.response.WeekStatisticsResponse
import java.time.LocalDate

@Composable
fun WeeklyEvolutionChart(
    weeks: List<WeekStatisticsResponse>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp)
            .height(172.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        weeks.forEach { week ->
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
                            .height((week.relapseCount * 20).toInt().dp)
                            .background(colorResource(R.color.chart_relapse))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((week.struggleCount * 20).toInt().dp)
                            .background(colorResource(R.color.chart_struggle))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((week.calmCount * 20).toInt().dp)
                            .background(colorResource(R.color.status_calm_text))
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${LocalDate.parse(week.startDate).dayOfMonth}–${LocalDate.parse(week.endDate).dayOfMonth}",
                    fontSize = 11.sp,
                    color = colorResource(R.color.text_secondary)
                )
            }
        }
    }
}