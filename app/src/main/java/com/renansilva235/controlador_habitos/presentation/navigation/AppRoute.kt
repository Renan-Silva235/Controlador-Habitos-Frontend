package com.renansilva235.controlador_habitos.presentation.navigation
import android.net.Uri
sealed class AppRoute(val route: String){
    data object Login : AppRoute("Login")
    data object Register : AppRoute("Register")
    data object Home : AppRoute("Home")
    data object CreateHabit : AppRoute("CreateHabit")
    data object VerificationEmail : AppRoute("verification_email/{email}"){
        fun createRoute(email: String) : String{
            return  "verification_email/${Uri.encode(email)}"
        }
    }
}