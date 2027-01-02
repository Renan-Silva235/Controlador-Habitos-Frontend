package com.renansilva235.controlador_habitos.presentation.navigation
import android.net.Uri
sealed class AppRoute(val route: String){
    data object Login : AppRoute("Login")
    data object Register : AppRoute("Register")
    data object Home : AppRoute("Home")
    data object Profile : AppRoute("Profile")
    data object ArchivedHabits : AppRoute("ArchivedHabits")
    data object CreateHabit : AppRoute("CreateHabit")
    data object EditHabit : AppRoute("edit_habit/{habitId}"){
        fun createRoute(habitId: String) : String{
            return  "edit_habit/${Uri.encode(habitId)}"
        }
    }
    data object HabitDetail : AppRoute("habit_detail/{habitId}"){
        fun createRoute(habitId: String) : String{
            return  "habit_detail/${Uri.encode(habitId)}"
        }
    }
    data object MonthPicker : AppRoute("month_picker/{firstMonth}/{selectedMonth}"){
        fun createRoute(firstMonth: String, selectedMonth: String) : String{
            return  "month_picker/${Uri.encode(firstMonth)}/${Uri.encode(selectedMonth)}"
        }
    }
    data object Statistics : AppRoute("statistics/{habitId}"){
        fun createRoute(habitId: String) : String{
            return  "statistics/${Uri.encode(habitId)}"
        }
    }
    data object VerificationEmail : AppRoute("verification_email/{email}"){
        fun createRoute(email: String) : String{
            return  "verification_email/${Uri.encode(email)}"
        }
    }
}