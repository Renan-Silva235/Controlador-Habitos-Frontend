package com.renansilva235.controlador_habitos.viewModel.user

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.RegisterApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.ResendCodeRequest
import com.renansilva235.controlador_habitos.data.remote.dto.request.VerifyEmailRequest
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException


class VerificationEmailViewModel(
    private val registerApi: RegisterApi = RegisterApi.instance
) : ViewModel(){
    var code by mutableStateOf("")
        private set
    var codeError by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set

    var email by mutableStateOf("")

    var verifySuccess by mutableStateOf<StringValue>(StringValue.Empty)
        private set
    var verifyError by mutableStateOf<StringValue>(StringValue.Empty)
        private set

    private var timerJob: kotlinx.coroutines.Job? = null

    var remainingSeconds by mutableStateOf(300)
        private set

    var remainingAttempts by mutableStateOf(5)
        private set

    var resendSuccess by mutableStateOf<StringValue>(StringValue.Empty)
        private set

    fun onCodeChange(newValue: String){
        if(newValue.length <= 6 && newValue.all {it.isDigit()}){
            code = newValue
            if(codeError) codeError = false
            verifyError = StringValue.Empty
        }
    }

    fun isCodeValid(): Boolean {
        return code.length == 6
    }

    fun verifyCode(){
        if(!isCodeValid()){
            codeError = true
            return
        }

        viewModelScope.launch {
            isLoading = true
            verifySuccess = StringValue.Empty
            verifyError = StringValue.Empty

            try {
                val response = registerApi.verifyEmail(
                    VerifyEmailRequest(
                        email = email.trim(),
                        code = code.trim()
                    )
                )

                if(response.success && response.code == "VALID_CODE") verifySuccess = StringValue.StringResource(R.string.register_success)
            }catch (error: HttpException){
                val rawError = error.response()?.errorBody()?.string()
                when {
                    rawError?.contains("INVALID_CODE") == true -> {
                        if (remainingAttempts > 0) remainingAttempts--
                        verifyError = StringValue.StringResource(R.string.invalid_code)
                    }
                    rawError?.contains("EXPIRED_CODE") == true -> {
                        if (remainingAttempts > 0) remainingAttempts--
                        verifyError = StringValue.StringResource(R.string.expired_code)
                    }
                    rawError?.contains("TOO_MANY_ATTEMPTS") == true -> {
                        remainingAttempts = 0
                        verifyError = StringValue.StringResource(R.string.too_many_attempts)
                    }
                    else -> verifyError = StringValue.StringResource(R.string.unknown_error)
                }
            }catch (error: IOException){
                verifyError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun resendCode(){
        viewModelScope.launch {
            isLoading = true
            verifySuccess = StringValue.Empty
            verifyError = StringValue.Empty

            try {
                val response = registerApi.resendCode(
                    ResendCodeRequest(email = email.trim())
                )
                code = ""
                resendSuccess = StringValue.StringResource(R.string.resend_code_success)
                resetVerificationLimits()
            }catch (error: HttpException) {
                verifyError = StringValue.StringResource(R.string.unknown_error)
            }catch (error: IOException) {
                verifyError = StringValue.StringResource(R.string.network_error)
            }finally {
                isLoading = false
            }
        }
    }

    fun startCountdown(seconds: Int = 300) {
        timerJob?.cancel()
        remainingSeconds = seconds
        timerJob = viewModelScope.launch {
            while (remainingSeconds > 0) {
                kotlinx.coroutines.delay(1000L)
                remainingSeconds--
            }
        }
    }

    fun resetVerificationLimits(seconds: Int = 300, attempts: Int = 5) {
        remainingAttempts = attempts
        startCountdown(seconds)
    }
}