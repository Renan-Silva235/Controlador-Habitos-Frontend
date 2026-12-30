package com.renansilva235.controlador_habitos.presentation.screens.statistics

import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.api.StatisticsApi
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.presentation.screens.habit.components.HabitStatCard
import com.renansilva235.controlador_habitos.presentation.screens.statistics.components.MonthlyEvolutionChart
import com.renansilva235.controlador_habitos.presentation.screens.statistics.components.StatisticsCountCard
import com.renansilva235.controlador_habitos.presentation.screens.statistics.components.StatisticsMonthSelector
import com.renansilva235.controlador_habitos.presentation.screens.statistics.components.WeeklyEvolutionChart
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.DateFormatter
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.statistics.StatisticsViewModel
import java.time.LocalDateTime
import java.time.format.TextStyle

@Composable
fun StatisticsScreen(
    habitId: String,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val viewModel: StatisticsViewModel = viewModel(
        key = habitId,
        factory = viewModelFactory {
            initializer {
                val tokenStorage = TokenStorage(context)
                StatisticsViewModel(
                    HabitApi.create(tokenStorage),
                    StatisticsApi.create(tokenStorage),
                    habitId
                )
            }
        }
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val habit = viewModel.habit
    val summary = viewModel.summary

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    LaunchedEffect(viewModel.loadError) {
        if (viewModel.loadError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.loadError.asString(context)
            )
        }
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

            item {
                Text(
                    text = stringResource(R.string.statistics_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = colorResource(R.color.second)
                )
            }

            if (habit == null || summary == null) {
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
                item {
                    Text(
                        text = habit.name,
                        fontSize = 16.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.statistics_summary_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorResource(R.color.second)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HabitStatCard(
                            iconRes = R.drawable.ic_flame,
                            value = summary.currentStreak.toString(),
                            label = stringResource(R.string.current_streak),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HabitStatCard(
                            iconRes = R.drawable.ic_trophy,
                            value = summary.longestStreak.toString(),
                            label = stringResource(R.string.longest_streak),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatisticsCountCard(
                            value = summary.calmCount.toString(),
                            label = stringResource(R.string.statistics_calm),
                            valueColorRes = R.color.status_calm_text,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        StatisticsCountCard(
                            value = summary.struggleCount.toString(),
                            label = stringResource(R.string.statistics_struggle),
                            valueColorRes = R.color.status_struggle_text,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        StatisticsCountCard(
                            value = summary.relapseCount.toString(),
                            label = stringResource(R.string.relapses),
                            valueColorRes = R.color.status_relapse_text,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                item {
                    Text(
                        text = stringResource(
                            R.string.statistics_since,
                            DateFormatter.fullDate(
                                LocalDateTime.parse(habit.createdAt).toLocalDate(),
                                locale
                            )
                        ),
                        fontSize = 12.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }

                item {
                    StatisticsMonthSelector(
                        selectedMonth = viewModel.selectedMonth,
                        months = viewModel.availableMonths,
                        onSelect = { viewModel.selectMonth(it) }
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.statistics_weekly_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorResource(R.color.second)
                    )
                }

                val weeksWithRecords = viewModel.weeks.filter {
                    it.calmCount + it.struggleCount + it.relapseCount > 0
                }

                item {
                    when (weeksWithRecords.size) {
                        0 -> StatisticsTextCard(
                            text = stringResource(R.string.statistics_empty)
                        )

                        1 -> StatisticsTextCard(
                            text = viewModel.selectedMonth.month
                                .getDisplayName(TextStyle.FULL_STANDALONE, locale)
                                .replaceFirstChar { it.titlecase(locale) } +
                                    " " + viewModel.selectedMonth.year + "\n" +
                                    stringResource(
                                        R.string.statistics_month_summary,
                                        viewModel.weeks.sumOf { it.calmCount },
                                        viewModel.weeks.sumOf { it.struggleCount },
                                        viewModel.weeks.sumOf { it.relapseCount }
                                    )
                        )

                        else -> WeeklyEvolutionChart(weeks = viewModel.weeks)
                    }
                }

                item {
                    Text(
                        text = stringResource(R.string.statistics_color_hint),
                        fontSize = 12.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.statistics_monthly_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = colorResource(R.color.second)
                    )
                }

                item {
                    MonthlyEvolutionChart(months = viewModel.months)
                }
            }
        }
    }
}

@Composable
private fun StatisticsTextCard(text: String) {
    Text(
        text = text,
        fontSize = 15.sp,
        color = colorResource(R.color.text_secondary),
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp)
    )
}