package com.renansilva235.controlador_habitos.presentation.screens.habit.components

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R

@Composable
fun CalendarLegend(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LegendItem(
            colorRes = R.color.status_calm_text,
            textRes = R.string.legend_calm
        )
        LegendItem(
            colorRes = R.color.status_struggle_text,
            textRes = R.string.legend_struggle
        )
        LegendItem(
            colorRes = R.color.status_relapse_text,
            textRes = R.string.legend_relapse
        )
    }
}

@Composable
private fun LegendItem(
    @ColorRes colorRes: Int,
    @StringRes textRes: Int
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(colorResource(colorRes), CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(textRes),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colorResource(colorRes)
        )
    }
}