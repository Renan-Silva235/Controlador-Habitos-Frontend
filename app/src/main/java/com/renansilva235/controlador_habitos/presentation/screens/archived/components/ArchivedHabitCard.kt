package com.renansilva235.controlador_habitos.presentation.screens.archived.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.dto.response.ArchivedHabitResponse

@Composable
fun ArchivedHabitCard(
    habit: ArchivedHabitResponse,
    archivedOn: String,
    onViewHistory: () -> Unit,
    onRestore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(
                width = 1.dp,
                color = colorResource(R.color.primary).copy(alpha = 0.15f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = habit.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colorResource(R.color.second)
            )

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = colorResource(R.color.text_primary)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.restore_habit),
                                color = colorResource(R.color.primary),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRestore()
                        }
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.archived_on, archivedOn),
            fontSize = 12.sp,
            color = colorResource(R.color.text_secondary)
        )

        Text(
            text = stringResource(
                R.string.habit_card_longest_streak,
                pluralStringResource(
                    R.plurals.days_count,
                    habit.longestStreak,
                    habit.longestStreak
                )
            ),
            fontSize = 16.sp,
            color = colorResource(R.color.text_primary)
        )

        Text(
            text = pluralStringResource(
                R.plurals.archived_relapse_count,
                habit.relapseCount.toInt(),
                habit.relapseCount.toInt()
            ),
            fontSize = 14.sp,
            color = colorResource(R.color.status_relapse_text)
        )

        Button(
            onClick = onViewHistory,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.backgroundBannerColor),
                contentColor = colorResource(R.color.primary)
            )
        ) {
            Text(
                text = stringResource(R.string.view_history).uppercase(),
                fontWeight = FontWeight.Bold
            )
        }
    }
}