package com.renansilva235.controlador_habitos.viewModel.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.LoginApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.LoginRequest
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel(
    private val tokenStorage: TokenStorage,
    private val loginApi: LoginApi = LoginApi.instance
) : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var rememberMe by mutableStateOf(false)

    var emailError by mutableStateOf(false)
    var passwordError by mutableStateOf(false)

    var emailRequiredError by mutableStateOf(false)
    var passwordRequiredError by mutableStateOf(false)

    var isLoading by mutableStateOf(false)
    var loginSuccess by mutableStateOf(false)
    var emailNotVerified by mutableStateOf(false)
    var loginError by mutableStateOf<StringValue>(StringValue.Empty)

    fun isEmailValid(): Boolean {
        return email.isNotBlank() &&
                Patterns.EMAIL_ADDRESS
                    .matcher(email)
                    .matches()
    }

    fun isPasswordValid(): Boolean {
        return password.isNotBlank() && password.length >= 6
    }

    fun validateForm(): Boolean {
        emailError = !isEmailValid()
        passwordError = !isPasswordValid()

        emailRequiredError = email.isBlank()
        passwordRequiredError = password.isBlank()

        return !emailError && !passwordError
    }

    fun login() {
        if (!validateForm()) return

        viewModelScope.launch {
            isLoading = true
            loginSuccess = false
            emailNotVerified = false
            loginError = StringValue.Empty

            try {
                // TODO: trocar notificationToken pelo valor real (Firebase)
                val response = loginApi.login(
                    LoginRequest(
                        email = email.trim().lowercase(),
                        password = password,
                        deviceName = android.os.Build.MODEL,
                        notificationToken = "TEMPORARY_TOKEN"
                    )
                )

                tokenStorage.saveTokens(response.accessToken, response.refreshToken)
                loginSuccess = true
            } catch (error: HttpException) {
                val rawError = error.response()?.errorBody()?.string()
                when {
                    rawError?.contains("EMAIL_NOT_VERIFIED") == true -> emailNotVerified = true
                    rawError?.contains("TOO_MANY_ATTEMPTS") == true -> loginError = StringValue.StringResource(R.string.too_many_login_attempts)
                    rawError?.contains("UNAUTHORIZED_LOGIN") == true -> loginError = StringValue.StringResource(R.string.login_error)
                    else -> loginError = StringValue.StringResource(R.string.unknown_error)
                }
            } catch (error: IOException) {
                loginError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun clearFields() {
        email = ""
        password = ""
        rememberMe = false
        loginSuccess = false
        emailNotVerified = false
        loginError = StringValue.Empty
    }
}