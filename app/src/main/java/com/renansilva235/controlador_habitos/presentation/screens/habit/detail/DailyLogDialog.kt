package com.renansilva235.controlador_habitos.presentation.screens.habit.detail

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus
import com.renansilva235.controlador_habitos.utils.localization.DateFormatter
import java.time.LocalDate

@Composable
fun DailyLogDialog(
    date: LocalDate,
    selectedStatus: DailyLogStatus?,
    isSaving: Boolean,
    onSelect: (DailyLogStatus) -> Unit,
    onDismiss: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 30.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Text(
                text = DateFormatter.fullDate(date, locale),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.text_secondary)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.daily_log_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colorResource(R.color.second)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.daily_log_subtitle),
                fontSize = 14.sp,
                color = colorResource(R.color.text_secondary)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DailyLogOption(
                    textRes = R.string.daily_log_option_calm,
                    textColorRes = R.color.status_calm_text,
                    backgroundColorRes = R.color.backgroundBannerColor,
                    selected = selectedStatus == DailyLogStatus.TRANQUILO,
                    enabled = !isSaving,
                    onClick = { onSelect(DailyLogStatus.TRANQUILO) }
                )
                DailyLogOption(
                    textRes = R.string.daily_log_option_struggle,
                    textColorRes = R.color.status_struggle_text,
                    backgroundColorRes = R.color.status_struggle_background,
                    selected = selectedStatus == DailyLogStatus.DIFICULDADE,
                    enabled = !isSaving,
                    onClick = { onSelect(DailyLogStatus.DIFICULDADE) }
                )
                DailyLogOption(
                    textRes = R.string.daily_log_option_relapse,
                    textColorRes = R.color.status_relapse_text,
                    backgroundColorRes = R.color.status_relapse_background,
                    selected = selectedStatus == DailyLogStatus.RECAIDA,
                    enabled = !isSaving,
                    onClick = { onSelect(DailyLogStatus.RECAIDA) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.cancel).uppercase(),
                color = colorResource(R.color.primary),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(enabled = !isSaving, onClick = onDismiss)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun DailyLogOption(
    @StringRes textRes: Int,
    @ColorRes textColorRes: Int,
    @ColorRes backgroundColorRes: Int,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colorResource(backgroundColorRes))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = colorResource(textColorRes),
                unselectedColor = colorResource(textColorRes)
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(textRes),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(textColorRes)
        )
    }
}