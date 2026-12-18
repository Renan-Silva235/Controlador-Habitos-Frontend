package com.renansilva235.controlador_habitos.viewModel.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.CreateHabitRequest
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class CreateHabitViewModel(
    private val habitApi: HabitApi
) : ViewModel() {
    var name by mutableStateOf("")

    var nameError by mutableStateOf(false)
    var nameRequiredError by mutableStateOf(false)

    var isLoading by mutableStateOf(false)
    var createSuccess by mutableStateOf(false)
    var createError by mutableStateOf<StringValue>(StringValue.Empty)

    fun isNameValid(): Boolean {
        return name.isNotBlank() && name.trim().length in 1..100
    }

    fun validateForm(): Boolean {
        nameError = !isNameValid()
        nameRequiredError = name.isBlank()

        return !nameError
    }

    fun createHabit() {
        if (!validateForm()) return

        viewModelScope.launch {
            isLoading = true
            createSuccess = false
            createError = StringValue.Empty

            try {
                habitApi.create(CreateHabitRequest(name = name.trim()))
                createSuccess = true
            } catch (error: HttpException) {
                createError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                createError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun clearFields() {
        name = ""
        nameError = false
        nameRequiredError = false
        createSuccess = false
        createError = StringValue.Empty
    }
}