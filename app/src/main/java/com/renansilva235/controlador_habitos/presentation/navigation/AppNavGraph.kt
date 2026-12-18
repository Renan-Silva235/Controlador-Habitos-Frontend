package com.renansilva235.controlador_habitos.presentation.navigation


import androidx.compose.runtime.Composable // import puxa o Composable de fora
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.renansilva235.controlador_habitos.presentation.screens.auth.LoginScreen
import com.renansilva235.controlador_habitos.presentation.screens.habit.create.CreateHabitScreen
import com.renansilva235.controlador_habitos.presentation.screens.habit.edit.EditHabitScreen
import com.renansilva235.controlador_habitos.presentation.screens.home.HomeScreen
import com.renansilva235.controlador_habitos.presentation.screens.user.RegisterScreen
import com.renansilva235.controlador_habitos.presentation.screens.user.VerificationEmailScreen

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

        composable(route = AppRoute.Home.route) {
            HomeScreen(
                onNavigateToCreateHabit = {
                    navController.navigate(AppRoute.CreateHabit.route)
                },
                onEditHabit = { habit ->
                    navController.navigate(AppRoute.EditHabit.createRoute(habit.id))
                }
            )
        }

        composable(route = AppRoute.CreateHabit.route) {
            CreateHabitScreen(
                onNavigateBack = { navController.popBackStack() },
                onHabitCreated = { navController.popBackStack() }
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
                onHabitUpdated = { navController.popBackStack() }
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