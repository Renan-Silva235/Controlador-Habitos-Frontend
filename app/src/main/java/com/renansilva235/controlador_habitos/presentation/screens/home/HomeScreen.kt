package com.renansilva235.controlador_habitos.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.enums.HabitSortOrder
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import com.renansilva235.controlador_habitos.viewModel.home.HomeViewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.res.pluralStringResource
import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus
@Composable
fun HomeScreen(
    onNavigateToCreateHabit: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToHowItWorks: () -> Unit = {},
    onOpenHabit: (HabitResponse) -> Unit = {},
    onEditHabit: (HabitResponse) -> Unit = {},
    confirmationMessage: Int? = null,
    onConfirmationShown: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HomeViewModel(HabitApi.create(TokenStorage(context))) }
        }
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val filteredHabits = viewModel.filteredHabits
    var habitToArchive by remember { mutableStateOf<HabitResponse?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadHabits()
    }

    LaunchedEffect(confirmationMessage) {
        if (confirmationMessage != null) {
            delay(4000)
            onConfirmationShown()
        }
    }

    LaunchedEffect(viewModel.archivedHabitName) {
        if (viewModel.archivedHabitName != null) {
            delay(4000)
            viewModel.clearArchivedMessage()
        }
    }

    LaunchedEffect(viewModel.loadError) {
        if (viewModel.loadError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.loadError.asString(context)
            )
        }
    }

    LaunchedEffect(viewModel.archiveError) {
        if (viewModel.archiveError != StringValue.Empty) {
            snackbarHostState.showSnackbar(
                message = viewModel.archiveError.asString(context)
            )
        }
    }

    habitToArchive?.let { habit ->
        ArchiveHabitDialog(
            onConfirm = {
                viewModel.archiveHabit(habit)
                habitToArchive = null
            },
            onDismiss = { habitToArchive = null },
            isLoading = viewModel.isArchiving
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = colorResource(R.color.background),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToCreateHabit() },
                containerColor = colorResource(R.color.primary),
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeHeader(
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToSettings = onNavigateToSettings
                )
            }

            item {
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_habit_placeholder),
                            modifier = Modifier.alpha(0.5f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = colorResource(R.color.primary)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = colorResource(R.color.primary),
                        unfocusedBorderColor = colorResource(R.color.primary).copy(alpha = 0.2f),
                        focusedTextColor = colorResource(R.color.text_primary),
                        unfocusedTextColor = colorResource(R.color.text_primary),
                    ),
                    singleLine = true
                )
            }

            confirmationMessage?.let { messageResId ->
                item {
                    HomeMessageBanner(message = stringResource(messageResId))
                }
            }

            viewModel.archivedHabitName?.let { habitName ->
                item {
                    HomeMessageBanner(
                        message = stringResource(R.string.habit_archived, habitName)
                    )
                }
            }

            if (viewModel.habits.isNotEmpty()) {
                item {
                    SortOrderDropdown(
                        selected = viewModel.sortOrder,
                        onSelect = { viewModel.changeSortOrder(it) }
                    )
                }
            }

            when {
                viewModel.isLoading && viewModel.habits.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colorResource(R.color.primary))
                        }
                    }
                }

                viewModel.searchQuery.isNotBlank() && filteredHabits.isEmpty() -> {
                    item {
                        NoResultsCard(onClearSearch = { viewModel.clearSearch() })
                    }
                }

                viewModel.habits.isEmpty() -> {
                    item {
                        EmptyHabitsCard(
                            onCreateHabit = onNavigateToCreateHabit,
                            onHowItWorks = onNavigateToHowItWorks
                        )
                    }
                }

                else -> {
                    items(filteredHabits, key = { it.id }) { habit ->
                        HabitCard(
                            habit = habit,
                            onClick = { onOpenHabit(habit) },
                            onEditName = { onEditHabit(habit) },
                            onArchive = { habitToArchive = habit }
                        )
                    }
                }
            }
        }
    }
}

// faixa verde de confirmação (hábito criado, nome atualizado...)
@Composable
fun HomeMessageBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.backgroundBannerColor))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = colorResource(R.color.primary),
            modifier = Modifier.size(18.dp)
        )

        Text(
            text = message,
            color = colorResource(R.color.primary),
            fontSize = 14.sp
        )
    }
}

@Composable
fun HomeHeader(
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = colorResource(R.color.second)
        )

        Row {
            IconButton(onClick = { onNavigateToProfile() }) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = colorResource(R.color.primary)
                )
            }

            IconButton(onClick = { onNavigateToSettings() }) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = colorResource(R.color.primary)
                )
            }
        }
    }
}

// seletor de ordenação
@Composable
fun SortOrderDropdown(
    selected: HabitSortOrder,
    onSelect: (HabitSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier.clickable { expanded = true },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(sortOrderLabel(selected)),
                fontSize = 14.sp,
                color = colorResource(R.color.text_primary),
                modifier = Modifier.alpha(0.6f)
            )

            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = colorResource(R.color.text_primary),
                modifier = Modifier.alpha(0.6f)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            HabitSortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(stringResource(sortOrderLabel(order))) },
                    onClick = {
                        expanded = false
                        onSelect(order)
                    }
                )
            }
        }
    }
}

private fun sortOrderLabel(order: HabitSortOrder): Int {
    return when (order) {
        HabitSortOrder.RECENT -> R.string.sort_recent
        HabitSortOrder.OLDEST -> R.string.sort_oldest
        HabitSortOrder.AZ -> R.string.sort_az
        HabitSortOrder.ZA -> R.string.sort_za
    }
}

@Composable
fun HabitCard(
    habit: HabitResponse,
    onClick: () -> Unit,
    onEditName: () -> Unit,
    onArchive: () -> Unit,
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
            .clickable { onClick() }
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colorResource(R.color.backgroundBannerColor)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Smartphone,
                    contentDescription = null,
                    tint = colorResource(R.color.primary)
                )
            }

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
                        tint = colorResource(R.color.primary)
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
                                text = stringResource(R.string.habit_menu_edit_name),
                                color = colorResource(R.color.primary),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEditName()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.habit_menu_archive),
                                color = colorResource(R.color.primary),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onArchive()
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = pluralStringResource(
                    R.plurals.days_count,
                    habit.currentStreak,
                    habit.currentStreak
                ),
                modifier = Modifier.weight(1f),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.second)
            )

            Text(
                text = stringResource(R.string.current_streak),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 4.dp),
                fontSize = 12.sp,
                color = colorResource(R.color.text_secondary)
            )
        }

        Text(
            text = stringResource(
                R.string.habit_card_longest_streak,
                pluralStringResource(
                    R.plurals.days_count,
                    habit.longestStreak,
                    habit.longestStreak
                )
            ),
            fontSize = 14.sp,
            color = colorResource(R.color.text_secondary)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.habit_card_last_log),
                fontSize = 13.sp,
                color = colorResource(R.color.text_secondary)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            colorResource(lastLogColor(habit.lastLogStatus)),
                            CircleShape
                        )
                )

                Text(
                    text = stringResource(lastLogLabel(habit.lastLogStatus)),
                    modifier = Modifier.padding(start = 6.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(lastLogColor(habit.lastLogStatus))
                )
            }
        }
    }
}

private fun lastLogLabel(status: DailyLogStatus?): Int {
    return when (status) {
        DailyLogStatus.TRANQUILO -> R.string.last_log_calm
        DailyLogStatus.DIFICULDADE -> R.string.last_log_struggle
        DailyLogStatus.RECAIDA -> R.string.last_log_relapse
        null -> R.string.last_log_none
    }
}

private fun lastLogColor(status: DailyLogStatus?): Int {
    return when (status) {
        DailyLogStatus.TRANQUILO -> R.color.status_calm_text
        DailyLogStatus.DIFICULDADE -> R.color.status_struggle_text
        DailyLogStatus.RECAIDA -> R.color.status_relapse_text
        null -> R.color.text_secondary
    }
}

// estado vazio: nenhum hábito criado
@Composable
fun EmptyHabitsCard(
    onCreateHabit: () -> Unit,
    onHowItWorks: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colorResource(R.color.backgroundBannerColor))
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .border(1.5.dp, colorResource(R.color.primary), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colorResource(R.color.primary)
                )
            }

            Text(
                text = stringResource(R.string.home_empty_title),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colorResource(R.color.second)
            )

            Text(
                text = stringResource(R.string.home_empty_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = colorResource(R.color.second)
            )

            Text(
                text = stringResource(R.string.home_empty_description),
                color = colorResource(R.color.text_primary),
                modifier = Modifier.alpha(0.6f)
            )
        }

        Button(
            onClick = { onCreateHabit() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary),
                contentColor = Color.White
            )
        ) {
            Text(
                text = stringResource(R.string.create_habit).uppercase(),
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = stringResource(R.string.how_it_works),
            color = colorResource(R.color.primary),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { onHowItWorks() }
                .padding(8.dp)
        )
    }
}

// estado da busca sem resultado
@Composable
fun NoResultsCard(
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colorResource(R.color.backgroundBannerColor))
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = colorResource(R.color.primary),
                modifier = Modifier.size(44.dp)
            )

            Text(
                text = stringResource(R.string.search_no_results),
                style = MaterialTheme.typography.titleLarge,
                color = colorResource(R.color.second)
            )
        }

        Button(
            onClick = { onClearSearch() },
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
                text = stringResource(R.string.clear_search),
                fontWeight = FontWeight.Bold
            )
        }
    }
}