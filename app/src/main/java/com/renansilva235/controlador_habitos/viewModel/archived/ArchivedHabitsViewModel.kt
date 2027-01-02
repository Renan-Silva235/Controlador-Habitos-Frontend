package com.renansilva235.controlador_habitos.viewModel.archived

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.ArchivedHabitResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ArchivedHabitsViewModel(
    private val habitApi: HabitApi
) : ViewModel() {
    var habits by mutableStateOf<List<ArchivedHabitResponse>>(emptyList())

    var isLoading by mutableStateOf(false)
    var loadError by mutableStateOf<StringValue>(StringValue.Empty)

    var isRestoring by mutableStateOf(false)
    var restoreError by mutableStateOf<StringValue>(StringValue.Empty)
    var restoredHabitName by mutableStateOf<String?>(null)

    fun loadHabits() {
        viewModelScope.launch {
            isLoading = true
            loadError = StringValue.Empty

            try {
                habits = habitApi.listArchived()
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun restoreHabit(habit: ArchivedHabitResponse) {
        viewModelScope.launch {
            isRestoring = true
            restoreError = StringValue.Empty

            try {
                habitApi.restore(habit.id)
                habits = habits.filter { it.id != habit.id }
                restoredHabitName = habit.name
            } catch (error: HttpException) {
                restoreError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                restoreError = StringValue.StringResource(R.string.network_error)
            } finally {
                isRestoring = false
            }
        }
    }

    fun clearRestoredMessage() {
        restoredHabitName = null
    }
}