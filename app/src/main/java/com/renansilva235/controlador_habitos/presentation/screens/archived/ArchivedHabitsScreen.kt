package com.renansilva235.controlador_habitos.presentation.screens.archived

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.ArchivedHabitResponse
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.presentation.screens.archived.components.ArchivedHabitCard
import com.renansilva235.controlador_habitos.presentation.screens.archived.components.RestoreHabitDialog
import com.renansilva235.controlador_habitos.presentation.screens.home.HomeMessageBanner
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.DateFormatter
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.archived.ArchivedHabitsViewModel
import kotlinx.coroutines.delay
import java.time.LocalDateTime

@Composable
fun ArchivedHabitsScreen(
    onBack: () -> Unit,
    onOpenHabitHistory: (ArchivedHabitResponse) -> Unit
) {
    val context = LocalContext.current
    val viewModel: ArchivedHabitsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { ArchivedHabitsViewModel(HabitApi.create(TokenStorage(context))) }
        }
    )
    val snackbarHostState = remember { SnackbarHostState() }
    var habitToRestore by remember { mutableStateOf<ArchivedHabitResponse?>(null) }
    val locale = LocalConfiguration.current.locales[0]

    LaunchedEffect(Unit) {
        viewModel.loadHabits()
    }

    LaunchedEffect(viewModel.restoredHabitName) {
        if (viewModel.restoredHabitName != null) {
            delay(4000)
            viewModel.clearRestoredMessage()
        }
    }

    LaunchedEffect(viewModel.loadError) {
        if (viewModel.loadError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.loadError.asString(context)
            )
        }
    }

    LaunchedEffect(viewModel.restoreError) {
        if (viewModel.restoreError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.restoreError.asString(context)
            )
        }
    }

    habitToRestore?.let { habit ->
        RestoreHabitDialog(
            onConfirm = {
                viewModel.restoreHabit(habit)
                habitToRestore = null
            },
            onDismiss = { habitToRestore = null },
            isLoading = viewModel.isRestoring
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
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                BackButton(onClick = onBack)
            }

            item {
                Text(
                    text = stringResource(R.string.archived_habits_title),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.second)
                )
            }

            item {
                Text(
                    text = stringResource(R.string.archived_habits_subtitle),
                    fontSize = 16.sp,
                    color = colorResource(R.color.text_secondary)
                )
            }

            viewModel.restoredHabitName?.let { habitName ->
                item {
                    HomeMessageBanner(
                        message = stringResource(R.string.habit_restored, habitName)
                    )
                }
            }

            items(viewModel.habits, key = { it.id }) { habit ->
                ArchivedHabitCard(
                    habit = habit,
                    archivedOn = DateFormatter.shortDate(
                        LocalDateTime.parse(habit.archivedAt).toLocalDate(),
                        locale
                    ),
                    onViewHistory = { onOpenHabitHistory(habit) },
                    onRestore = { habitToRestore = habit }
                )
            }

            if (viewModel.habits.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.archived_habits_footer),
                        fontSize = 14.sp,
                        color = colorResource(R.color.text_secondary)
                    )
                }
            }
        }
    }
}