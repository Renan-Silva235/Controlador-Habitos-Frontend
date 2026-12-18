package com.renansilva235.controlador_habitos.viewModel.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.enums.HabitSortOrder
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class HomeViewModel(
    private val habitApi: HabitApi
) : ViewModel() {
    var habits by mutableStateOf<List<HabitResponse>>(emptyList())
    var searchQuery by mutableStateOf("")
    var sortOrder by mutableStateOf(HabitSortOrder.RECENT)

    var isLoading by mutableStateOf(false)
    var loadError by mutableStateOf<StringValue>(StringValue.Empty)

    var isArchiving by mutableStateOf(false)
    var archivedHabitName by mutableStateOf<String?>(null)
    var archiveError by mutableStateOf<StringValue>(StringValue.Empty)

    val filteredHabits: List<HabitResponse>
        get() = habits.filter { habit ->
            habit.name.contains(searchQuery.trim(), ignoreCase = true)
        }

    fun loadHabits() {
        viewModelScope.launch {
            isLoading = true
            loadError = StringValue.Empty

            try {
                habits = habitApi.list(sortOrder.param)
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun changeSortOrder(newSortOrder: HabitSortOrder) {
        sortOrder = newSortOrder
        loadHabits()
    }

    fun clearSearch() {
        searchQuery = ""
    }

    fun archiveHabit(habit: HabitResponse) {
        viewModelScope.launch {
            isArchiving = true
            archivedHabitName = null
            archiveError = StringValue.Empty

            try {
                habitApi.archive(habit.id)
                habits = habits.filter { it.id != habit.id }
                archivedHabitName = habit.name
            } catch (error: HttpException) {
                archiveError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                archiveError = StringValue.StringResource(R.string.network_error)
            } finally {
                isArchiving = false
            }
        }
    }

    fun clearArchivedMessage() {
        archivedHabitName = null
    }
}