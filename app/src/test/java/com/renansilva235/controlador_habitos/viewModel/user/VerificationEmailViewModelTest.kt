package com.renansilva235.controlador_habitos.viewModel.user

import com.renansilva235.controlador_habitos.data.remote.api.RegisterApi
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.dto.ApiResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import io.mockk.coEvery
import io.mockk.coVerify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.junit.After
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class VerificationEmailViewModelTest {

    private lateinit var registerApi: RegisterApi
    private lateinit var viewModel: VerificationEmailViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        registerApi = mockk()
        viewModel = VerificationEmailViewModel(registerApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun httpError(body: String): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), body)
        return HttpException(Response.error<ApiResponse>(400, errorBody))
    }

    private fun assertVerifyErrorResId(expected: Int) {
        val error = viewModel.verifyError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    @Test
    fun `initial state should be correct`() {
        assertEquals("", viewModel.code)
        assertFalse(viewModel.codeError)
        assertFalse(viewModel.isLoading)
        assertEquals(300, viewModel.remainingSeconds)
        assertEquals(5, viewModel.remainingAttempts)
    }

    @Test
    fun `onCodeChange with digits should update code`() {
        viewModel.onCodeChange("123")
        assertEquals("123", viewModel.code)
    }

    @Test
    fun `onCodeChange with letters should be ignored`() {
        viewModel.onCodeChange("12a")
        assertEquals("", viewModel.code)
    }

    @Test
    fun `onCodeChange with more than 6 digits should be ignored`() {
        viewModel.onCodeChange("1234567")
        assertEquals("", viewModel.code)
    }

    @Test
    fun `isCodeValid with 6 digits should be true`() {
        viewModel.onCodeChange("123456")
        assertTrue(viewModel.isCodeValid())
    }

    @Test
    fun `isCodeValid with less than 6 digits should be false`() {
        viewModel.onCodeChange("12345")
        assertFalse(viewModel.isCodeValid())
    }

    @Test
    fun `verifyCode with invalid code should set codeError`() {
        viewModel.onCodeChange("123")
        viewModel.verifyCode()
        assertTrue(viewModel.codeError)
    }

    @Test
    fun `verifyCode with success response should set verifySuccess`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.verifyEmail(any()) } returns ApiResponse(
            success = true,
            code = "VALID_CODE"
        )

        viewModel.verifyCode()
        advanceUntilIdle()

        assertTrue(viewModel.verifySuccess is StringValue.StringResource)
        assertEquals(
            R.string.register_success,
            (viewModel.verifySuccess as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `verifyCode with invalid code should decrease attempts and set error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.verifyEmail(any()) } throws httpError("INVALID_CODE")

        viewModel.verifyCode()
        advanceUntilIdle()

        assertEquals(4, viewModel.remainingAttempts)
        assertVerifyErrorResId(R.string.invalid_code)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `verifyCode with too many attempts should zero attempts and set error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.verifyEmail(any()) } throws httpError("TOO_MANY_ATTEMPTS")

        viewModel.verifyCode()
        advanceUntilIdle()

        assertEquals(0, viewModel.remainingAttempts)
        assertVerifyErrorResId(R.string.too_many_attempts)
    }

    @Test
    fun `verifyCode with expired code should decrease attempts and set error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.verifyEmail(any()) } throws httpError("EXPIRED_CODE")

        viewModel.verifyCode()
        advanceUntilIdle()

        assertEquals(4, viewModel.remainingAttempts)
        assertVerifyErrorResId(R.string.expired_code)
    }

    @Test
    fun `verifyCode with unknown http error should set unknown error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.verifyEmail(any()) } throws httpError("ANYTHING_ELSE")

        viewModel.verifyCode()
        advanceUntilIdle()

        assertEquals(5, viewModel.remainingAttempts)
        assertVerifyErrorResId(R.string.unknown_error)
    }

    @Test
    fun `verifyCode with network error should set network error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.verifyEmail(any()) } throws IOException()

        viewModel.verifyCode()
        advanceUntilIdle()

        assertVerifyErrorResId(R.string.network_error)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `resendCode with success should clear code and reset limits`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        viewModel.onCodeChange("123456")
        coEvery { registerApi.resendCode(any()) } returns Unit

        viewModel.resendCode()
        advanceTimeBy(1)

        assertEquals("", viewModel.code)
        assertEquals(5, viewModel.remainingAttempts)
        assertTrue(viewModel.resendSuccess is StringValue.StringResource)
        assertEquals(
            R.string.resend_code_success,
            (viewModel.resendSuccess as StringValue.StringResource).resId
        )
        viewModel.startCountdown(0)
    }

    @Test
    fun `resendCode with http error should set unknown error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        coEvery { registerApi.resendCode(any()) } throws httpError("ANYTHING_ELSE")

        viewModel.resendCode()
        advanceUntilIdle()

        assertVerifyErrorResId(R.string.unknown_error)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `resendCode with network error should set network error`() = runTest(testDispatcher) {
        viewModel.email = "renan@email.com"
        coEvery { registerApi.resendCode(any()) } throws IOException()

        viewModel.resendCode()
        advanceUntilIdle()

        assertVerifyErrorResId(R.string.network_error)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `startCountdown should decrease remainingSeconds every second`() = runTest(testDispatcher) {
        viewModel.startCountdown(3)
        advanceTimeBy(1001)

        assertEquals(2, viewModel.remainingSeconds)

        advanceUntilIdle()

        assertEquals(0, viewModel.remainingSeconds)
    }

    @Test
    fun `resetVerificationLimits should set attempts and seconds`() = runTest(testDispatcher) {
        viewModel.resetVerificationLimits(10, 3)

        assertEquals(3, viewModel.remainingAttempts)
        assertEquals(10, viewModel.remainingSeconds)

        advanceUntilIdle()
    }
}