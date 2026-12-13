package com.renansilva235.controlador_habitos.viewModel.user

import android.util.Patterns
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.data.remote.api.RegisterApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.RegisterRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.utils.localization.StringValue

class RegisterViewModel(
    private val registerApi: RegisterApi = RegisterApi.instance
) : ViewModel() {
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var passwordConfirm by mutableStateOf("")
    var termsAccepted by mutableStateOf(false)

    var nameError by mutableStateOf(false)
    var emailError by mutableStateOf(false)
    var passwordError by mutableStateOf(false)
    var passwordConfirmError by mutableStateOf(false)
    var termsAcceptedError by mutableStateOf(false)

    var nameRequiredError by mutableStateOf(false)
    var emailRequiredError by mutableStateOf(false)
    var passwordRequiredError by mutableStateOf(false)
    var passwordConfirmRequiredError by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var registerSuccess by mutableStateOf<Boolean>(false)
    var registerError by mutableStateOf<StringValue>(StringValue.Empty)
    fun isNameValid() : Boolean {
        return name.isNotBlank() &&
                name.trim().length in 3..100 &&
                name.matches(Regex("[\\p{L} ]+"))
    }

    fun isEmailValid() : Boolean {
        return email.isNotBlank() &&
                Patterns.EMAIL_ADDRESS
                    .matcher(email)
                    .matches()
    }

    fun isPasswordValid() : Boolean {
        return password.isNotBlank() && password.length >= 6
    }

    fun isPasswordConfirmationValid() : Boolean {
        return passwordConfirm.isNotBlank() && password == passwordConfirm
    }

    fun areTermsAccepted(): Boolean {
        return termsAccepted
    }

    fun validateForm() : Boolean {
        nameError = !isNameValid()
        emailError = !isEmailValid()
        passwordError = !isPasswordValid()
        passwordConfirmError = !isPasswordConfirmationValid()
        termsAcceptedError = !areTermsAccepted()

        nameRequiredError = name.isBlank()
        emailRequiredError = email.isBlank()
        passwordRequiredError = password.isBlank()
        passwordConfirmRequiredError = passwordConfirm.isBlank()

        if(nameError) name = ""
        if(emailError) email = ""
        if(passwordError) password = ""
        if(passwordConfirmError) passwordConfirm = ""

        return !nameError &&
                !emailError &&
                !passwordError &&
                !passwordConfirmError &&
                !termsAcceptedError
    }

    fun registerUser(){
        if(!validateForm()) return

        viewModelScope.launch {
            isLoading = true
            registerSuccess = false
            registerError = StringValue.Empty

            try {
                val response = registerApi.register(
                    RegisterRequest(
                        name = name.trim(),
                        email = email.trim().lowercase(),
                        password = password
                    )
                )

                if(response.success && response.code == "REGISTER_SUCCESS"){
                    registerSuccess = true
                }
            }catch (error: HttpException){
                val rawError = error.response()?.errorBody()?.string()
                registerError = when {
                    rawError?.contains("INVALID_ARGUMENTS_EMAILALREADYEXIST") == true -> StringValue.StringResource(R.string.email_already_exist)
                    rawError?.contains("INVALID_ARGUMENTS_EMAIL") == true -> StringValue.StringResource(R.string.email_error)
                    rawError?.contains("INVALID_ARGUMENTS_PASSWORD") == true -> StringValue.StringResource(R.string.password_error)
                    rawError?.contains("INTERNAL_ERROR_EMAIL") == true -> StringValue.StringResource(R.string.internal_error_email)
                    else -> StringValue.StringResource(R.string.unknown_error)

                }

            }
            catch (error: IOException){
                registerError = StringValue.StringResource(R.string.network_error)
            }
            finally {
                isLoading = false
            }
        }

    }

    fun clearFields(){
        name = ""
        email = ""
        password = ""
        passwordConfirm = ""
        termsAccepted = false
        registerSuccess = false
        registerError = StringValue.Empty
    }
}