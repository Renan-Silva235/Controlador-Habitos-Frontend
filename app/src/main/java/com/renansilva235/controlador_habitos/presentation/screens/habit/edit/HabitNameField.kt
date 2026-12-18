package com.renansilva235.controlador_habitos.presentation.screens.habit.edit

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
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
import com.renansilva235.controlador_habitos.presentation.components.BackButton
import com.renansilva235.controlador_habitos.presentation.screens.habit.components.HabitNameField
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.home.EditHabitViewModel

@Composable
fun EditHabitScreen(
    habitId: String,
    onNavigateBack: () -> Unit = {},
    onHabitUpdated: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: EditHabitViewModel = viewModel(
        factory = viewModelFactory {
            initializer { EditHabitViewModel(HabitApi.create(TokenStorage(context)), habitId) }
        }
    )
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadHabit()
    }

    LaunchedEffect(viewModel.updateSuccess) {
        if (viewModel.updateSuccess) {
            onHabitUpdated()
            viewModel.clearFields()
        }
    }

    LaunchedEffect(viewModel.loadError) {
        if (viewModel.loadError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.loadError.asString(context)
            )
        }
    }

    LaunchedEffect(viewModel.updateError) {
        if (viewModel.updateError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.updateError.asString(context)
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = colorResource(R.color.background)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colorResource(R.color.background))
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = if (isLandscape) 16.dp else 24.dp
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BackButton(onNavigateBack)

            Text(
                text = stringResource(R.string.edit_habit),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colorResource(R.color.second)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = if (isLandscape) 2 else 1,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HabitNameField(
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        placeholder = stringResource(R.string.habit_name_placeholder),
                        isError = viewModel.nameError,
                        errorMessage = stringResource(
                            if (viewModel.nameRequiredError) {
                                R.string.name_required
                            } else {
                                R.string.habit_name_error
                            }
                        )
                    )

                    Text(
                        text = stringResource(R.string.edit_habit_hint),
                        color = colorResource(R.color.text_primary),
                        fontSize = 13.sp,
                        modifier = Modifier.alpha(0.6f)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.saveHabit() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.primary),
                            contentColor = Color.White
                        ),
                        enabled = !viewModel.isSaving && !viewModel.isLoadingHabit
                    ) {
                        Text(
                            text = if (viewModel.isSaving) {
                                stringResource(R.string.saving).uppercase()
                            } else {
                                stringResource(R.string.save).uppercase()
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = { onNavigateBack() },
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
                            text = stringResource(R.string.cancel).uppercase(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}