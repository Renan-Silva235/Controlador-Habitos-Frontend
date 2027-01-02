package com.renansilva235.controlador_habitos.presentation.navigation


import androidx.compose.runtime.Composable // import puxa o Composable de fora
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.presentation.screens.auth.LoginScreen
import com.renansilva235.controlador_habitos.presentation.screens.habit.create.CreateHabitScreen
import com.renansilva235.controlador_habitos.presentation.screens.habit.detail.HabitDetailScreen
import com.renansilva235.controlador_habitos.presentation.screens.habit.detail.MonthPickerScreen
import com.renansilva235.controlador_habitos.presentation.screens.habit.edit.EditHabitScreen
import com.renansilva235.controlador_habitos.presentation.screens.home.HomeScreen
import com.renansilva235.controlador_habitos.presentation.screens.profile.ProfileScreen
import com.renansilva235.controlador_habitos.presentation.screens.statistics.StatisticsScreen
import com.renansilva235.controlador_habitos.presentation.screens.user.RegisterScreen
import com.renansilva235.controlador_habitos.presentation.screens.user.VerificationEmailScreen
import java.time.YearMonth
import com.renansilva235.controlador_habitos.presentation.screens.archived.ArchivedHabitsScreen
private const val CONFIRMATION_MESSAGE_KEY = "confirmation_message"
private const val PICKED_MONTH_KEY = "picked_month"

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Login.route
    ) {
        composable(route = AppRoute.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                },
                onNavigateToVerification = { email ->
                    navController.navigate(AppRoute.VerificationEmail.createRoute(email))
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoute.Register.route)
                }
            )
        }

        composable(route = AppRoute.Register.route) {
            RegisterScreen(
                onNavigateToVerification = { email ->
                    navController.navigate(AppRoute.VerificationEmail.createRoute(email))
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(route = AppRoute.Home.route) { backStackEntry ->
            val confirmationMessage by backStackEntry.savedStateHandle
                .getStateFlow<Int?>(CONFIRMATION_MESSAGE_KEY, null)
                .collectAsState()

            HomeScreen(
                onNavigateToCreateHabit = {
                    navController.navigate(AppRoute.CreateHabit.route)
                },
                onNavigateToProfile = {
                    navController.navigate(AppRoute.Profile.route)
                },
                onOpenHabit = { habit ->
                    navController.navigate(AppRoute.HabitDetail.createRoute(habit.id))
                },
                onEditHabit = { habit ->
                    navController.navigate(AppRoute.EditHabit.createRoute(habit.id))
                },
                confirmationMessage = confirmationMessage,
                onConfirmationShown = {
                    backStackEntry.savedStateHandle[CONFIRMATION_MESSAGE_KEY] = null
                }
            )
        }

        composable(route = AppRoute.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onOpenArchivedHabits = {
                    navController.navigate(AppRoute.ArchivedHabits.route)
                },
                onLogout = {}
            )
        }

        composable(route = AppRoute.ArchivedHabits.route) {
            ArchivedHabitsScreen(
                onBack = { navController.popBackStack() },
                onOpenHabitHistory = {}
            )
        }

        composable(route = AppRoute.CreateHabit.route) {
            CreateHabitScreen(
                onNavigateBack = { navController.popBackStack() },
                onHabitCreated = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(CONFIRMATION_MESSAGE_KEY, R.string.habit_created)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoute.EditHabit.route,
            arguments = listOf(
                navArgument("habitId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getString("habitId") ?: ""
            EditHabitScreen(
                habitId = habitId,
                onNavigateBack = { navController.popBackStack() },
                onHabitUpdated = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(CONFIRMATION_MESSAGE_KEY, R.string.habit_name_updated)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoute.HabitDetail.route,
            arguments = listOf(
                navArgument("habitId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getString("habitId") ?: ""
            val pickedMonth by backStackEntry.savedStateHandle
                .getStateFlow<String?>(PICKED_MONTH_KEY, null)
                .collectAsState()

            HabitDetailScreen(
                habitId = habitId,
                onBack = { navController.popBackStack() },
                onNavigateToStatistics = {
                    navController.navigate(AppRoute.Statistics.createRoute(habitId))
                },
                onNavigateToMonthPicker = { firstMonth, selectedMonth ->
                    navController.navigate(
                        AppRoute.MonthPicker.createRoute(
                            firstMonth.toString(),
                            selectedMonth.toString()
                        )
                    )
                },
                pickedMonth = pickedMonth,
                onPickedMonthHandled = {
                    backStackEntry.savedStateHandle[PICKED_MONTH_KEY] = null
                }
            )
        }

        composable(
            route = AppRoute.MonthPicker.route,
            arguments = listOf(
                navArgument("firstMonth") { type = NavType.StringType },
                navArgument("selectedMonth") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val firstMonth = backStackEntry.arguments?.getString("firstMonth")
                ?.let { YearMonth.parse(it) } ?: YearMonth.now()
            val selectedMonth = backStackEntry.arguments?.getString("selectedMonth")
                ?.let { YearMonth.parse(it) } ?: YearMonth.now()

            MonthPickerScreen(
                firstMonth = firstMonth,
                selectedMonth = selectedMonth,
                onMonthSelected = { month ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(PICKED_MONTH_KEY, month.toString())
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoute.Statistics.route,
            arguments = listOf(
                navArgument("habitId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getString("habitId") ?: ""
            StatisticsScreen(
                habitId = habitId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoute.VerificationEmail.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType }
            )
        ) { backStackEntry -> // backStackEntry guarda os dados da tela atual
            val email = backStackEntry.arguments?.getString("email") ?: ""
            VerificationEmailScreen(
                email = email,
                onNavigateBack = {navController.popBackStack()}
            )
        }
    }
}