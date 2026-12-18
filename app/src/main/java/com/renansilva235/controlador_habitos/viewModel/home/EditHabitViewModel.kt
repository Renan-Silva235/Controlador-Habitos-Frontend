package com.renansilva235.controlador_habitos.viewModel.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.UpdateHabitRequest
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class EditHabitViewModel(
    private val habitApi: HabitApi,
    private val habitId: String
) : ViewModel() {
    var name by mutableStateOf("")

    var nameError by mutableStateOf(false)
    var nameRequiredError by mutableStateOf(false)

    var isLoadingHabit by mutableStateOf(false)
    var loadError by mutableStateOf<StringValue>(StringValue.Empty)

    var isSaving by mutableStateOf(false)
    var updateSuccess by mutableStateOf(false)
    var updateError by mutableStateOf<StringValue>(StringValue.Empty)

    fun loadHabit() {
        viewModelScope.launch {
            isLoadingHabit = true
            loadError = StringValue.Empty

            try {
                name = habitApi.findById(habitId).name
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoadingHabit = false
            }
        }
    }

    fun isNameValid(): Boolean {
        return name.isNotBlank() && name.trim().length in 1..100
    }

    fun validateForm(): Boolean {
        nameError = !isNameValid()
        nameRequiredError = name.isBlank()

        return !nameError
    }

    fun saveHabit() {
        if (!validateForm()) return

        viewModelScope.launch {
            isSaving = true
            updateSuccess = false
            updateError = StringValue.Empty

            try {
                habitApi.update(habitId, UpdateHabitRequest(name = name.trim()))
                updateSuccess = true
            } catch (error: HttpException) {
                updateError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                updateError = StringValue.StringResource(R.string.network_error)
            } finally {
                isSaving = false
            }
        }
    }

    fun clearFields() {
        name = ""
        nameError = false
        nameRequiredError = false
        updateSuccess = false
        updateError = StringValue.Empty
        loadError = StringValue.Empty
    }
}