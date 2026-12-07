package com.renansilva235.controlador_habitos.presentation.navigation


import androidx.compose.runtime.Composable // import puxa o Composable de fora
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.renansilva235.controlador_habitos.presentation.screens.user.RegisterScreen
import com.renansilva235.controlador_habitos.presentation.screens.user.VerificationEmailScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Register.route
    ) {
        composable(route = AppRoute.Register.route) {
            RegisterScreen(
                onNavigateToVerification = { email ->
                    navController.navigate(AppRoute.VerificationEmail.createRoute(email))
                }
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