package com.renansilva235.controlador_habitos.viewModel.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.UserApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.UserResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ProfileViewModel(
    private val userApi: UserApi
) : ViewModel() {
    var user by mutableStateOf<UserResponse?>(null)

    var isLoading by mutableStateOf(false)
    var loadError by mutableStateOf<StringValue>(StringValue.Empty)

    fun loadUser() {
        viewModelScope.launch {
            isLoading = true
            loadError = StringValue.Empty

            try {
                user = userApi.me()
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }
}