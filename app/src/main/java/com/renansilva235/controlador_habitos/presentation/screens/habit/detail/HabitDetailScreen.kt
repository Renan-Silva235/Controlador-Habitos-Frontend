package com.renansilva235.controlador_habitos.presentation.screens.habit.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.DailyLogApi
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.api.StatisticsApi
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.presentation.screens.habit.components.CalendarLegend
import com.renansilva235.controlador_habitos.presentation.screens.habit.components.HabitRelapseCard
import com.renansilva235.controlador_habitos.presentation.screens.habit.components.HabitStatCard
import com.renansilva235.controlador_habitos.presentation.screens.habit.components.MonthCalendar
import com.renansilva235.controlador_habitos.presentation.screens.home.HomeMessageBanner
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.DateFormatter
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.habit.HabitDetailViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

@Composable
fun HabitDetailScreen(
    habitId: String,
    onBack: () -> Unit = {},
    onNavigateToStatistics: () -> Unit = {},
    onNavigateToMonthPicker: (YearMonth, YearMonth) -> Unit = { _, _ -> },
    pickedMonth: String? = null,
    onPickedMonthHandled: () -> Unit = {}
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val viewModel: HabitDetailViewModel = viewModel(
        key = habitId,
        factory = viewModelFactory {
            initializer {
                val tokenStorage = TokenStorage(context)
                HabitDetailViewModel(
                    HabitApi.create(tokenStorage),
                    DailyLogApi.create(tokenStorage),
                    StatisticsApi.create(tokenStorage),
                    habitId
                )
            }
        }
    )
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    val habit = viewModel.habit

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    LaunchedEffect(pickedMonth) {
        if (pickedMonth != null) {
            viewModel.selectMonth(YearMonth.parse(pickedMonth))
            onPickedMonthHandled()
        }
    }

    LaunchedEffect(viewModel.loadError) {
        if (viewModel.loadError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.loadError.asString(context)
            )
        }
    }

    LaunchedEffect(viewModel.saveError) {
        if (viewModel.saveError != StringValue.Empty) {
            selectedDate = null
            snackbarHostState.showSnackbar(
                message = viewModel.saveError.asString(context)
            )
        }
    }

    LaunchedEffect(viewModel.showLogUpdatedMessage) {
        if (viewModel.showLogUpdatedMessage) {
            delay(4000)
            viewModel.clearLogUpdatedMessage()
        }
    }

    selectedDate?.let { date ->
        DailyLogDialog(
            date = date,
            selectedStatus = viewModel.logs.firstOrNull { it.date == date.toString() }?.status,
            isSaving = viewModel.isSaving,
            onSelect = { status ->
                viewModel.saveLog(date, status) { selectedDate = null }
            },
            onDismiss = { selectedDate = null }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = colorResource(R.color.background)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                BackButton(onClick = onBack)
            }

            if (habit == null) {
                if (viewModel.isLoading) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colorResource(R.color.primary))
                        }
                    }
                }
            } else {
                val createdDate = LocalDateTime.parse(habit.createdAt).toLocalDate()

                item {
                    Text(
                        text = habit.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorResource(R.color.second)
                    )
                }

                item {
                    Text(
                        text = stringResource(
                            R.string.habit_created_on,
                            DateFormatter.fullDate(createdDate, locale)
                        ),
                        fontSize = 13.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HabitStatCard(
                            iconRes = R.drawable.ic_flame,
                            value = (viewModel.summary?.currentStreak ?: 0).toString(),
                            label = stringResource(R.string.current_streak),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HabitStatCard(
                            iconRes = R.drawable.ic_trophy,
                            value = (viewModel.summary?.longestStreak ?: 0).toString(),
                            label = stringResource(R.string.longest_streak),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HabitRelapseCard(
                            value = (viewModel.summary?.relapseCount ?: 0).toString(),
                            label = stringResource(R.string.relapses),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                item {
                    Button(
                        onClick = { onNavigateToStatistics() },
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
                            text = stringResource(R.string.view_statistics),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (viewModel.showLogUpdatedMessage) {
                    item {
                        HomeMessageBanner(message = stringResource(R.string.daily_log_updated))
                    }
                }

                item {
                    MonthCalendar(
                        month = viewModel.selectedMonth,
                        firstDate = createdDate,
                        logs = viewModel.logs,
                        canGoPrevious = viewModel.canGoPrevious,
                        canGoNext = viewModel.canGoNext,
                        onPrevious = { viewModel.goToPreviousMonth() },
                        onNext = { viewModel.goToNextMonth() },
                        onTitleClick = {
                            onNavigateToMonthPicker(viewModel.firstMonth, viewModel.selectedMonth)
                        },
                        onDayClick = { date -> selectedDate = date }
                    )
                }

                item {
                    CalendarLegend()
                }

                item {
                    Text(
                        text = stringResource(R.string.calendar_hint),
                        fontSize = 13.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }

                if (viewModel.selectedMonth != viewModel.currentMonth) {
                    item {
                        Text(
                            text = stringResource(
                                R.string.viewing_month,
                                DateFormatter.monthAndYear(viewModel.selectedMonth, locale)
                            ),
                            fontSize = 13.sp,
                            color = colorResource(R.color.text_secondary)
                        )
                    }
                }
            }
        }
    }
}