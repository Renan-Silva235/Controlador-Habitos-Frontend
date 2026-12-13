package com.renansilva235.controlador_habitos.viewModel.user

import com.renansilva235.controlador_habitos.data.remote.api.RegisterApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.ApiResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.utils.localization.StringValue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private lateinit var registerApi: RegisterApi
    private lateinit var viewModel: RegisterViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        registerApi = mockk()
        viewModel = RegisterViewModel(registerApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillValidForm() {
        viewModel.name = "Renan Teste"
        viewModel.email = "Renan@Email.com"
        viewModel.password = "123456"
        viewModel.passwordConfirm = "123456"
        viewModel.termsAccepted = true
    }

    private fun httpError(body: String): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), body)
        return HttpException(Response.error<ApiResponse>(400, errorBody))
    }

    private fun assertErrorResId(expected: Int) {
        val error = viewModel.registerError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    @Test
    fun `initial state should be empty`() {
        assertEquals("", viewModel.name)
        assertEquals("", viewModel.email)
        assertFalse(viewModel.isLoading)
        assertFalse(viewModel.registerSuccess)
    }

    @Test
    fun `password with less than 6 characters should be invalid`() {
        viewModel.password = "12345"
        assertFalse(viewModel.isPasswordValid())
    }

    @Test
    fun `password with 6 characters should be valid`() {
        viewModel.password = "123456"
        assertTrue(viewModel.isPasswordValid())
    }

    @Test
    fun `name with less than 3 characters should be invalid`() {
        viewModel.name = "Re"
        assertFalse(viewModel.isNameValid())
    }

    @Test
    fun `name with numbers should be invalid`() {
        viewModel.name = "Renan123"
        assertFalse(viewModel.isNameValid())
    }

    @Test
    fun `name with accents should be valid`() {
        viewModel.name = "João da Silva"
        assertTrue(viewModel.isNameValid())
    }

    @Test
    fun `different password confirmation should be invalid`() {
        viewModel.password = "123456"
        viewModel.passwordConfirm = "654321"
        assertFalse(viewModel.isPasswordConfirmationValid())
    }

    @Test
    fun `equal password confirmation should be valid`() {
        viewModel.password = "123456"
        viewModel.passwordConfirm = "123456"
        assertTrue(viewModel.isPasswordConfirmationValid())
    }

    @Test
    fun `terms not accepted should be invalid`() {
        viewModel.termsAccepted = false
        assertFalse(viewModel.areTermsAccepted())
    }

    @Test
    fun `valid email should be valid`() {
        viewModel.email = "renan@email.com"
        assertTrue(viewModel.isEmailValid())
    }

    @Test
    fun `email without at sign should be invalid`() {
        viewModel.email = "renanemail.com"
        assertFalse(viewModel.isEmailValid())
    }

    @Test
    fun `validateForm with all valid fields should return true`() {
        viewModel.name = "Renan Teste"
        viewModel.email = "renan@email.com"
        viewModel.password = "123456"
        viewModel.passwordConfirm = "123456"
        viewModel.termsAccepted = true

        assertTrue(viewModel.validateForm())
    }

    @Test
    fun `validateForm with empty fields should return false and set required errors`() {
        assertFalse(viewModel.validateForm())
        assertTrue(viewModel.nameRequiredError)
        assertTrue(viewModel.emailRequiredError)
        assertTrue(viewModel.passwordRequiredError)
        assertTrue(viewModel.passwordConfirmRequiredError)
    }

    @Test
    fun `registerUser with invalid form should not call api`() = runTest(testDispatcher) {
        viewModel.registerUser()
        advanceUntilIdle()

        coVerify(exactly = 0) { registerApi.register(any()) }
        assertFalse(viewModel.registerSuccess)
    }

    @Test
    fun `registerUser with success response should set registerSuccess`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } returns ApiResponse(
            success = true,
            code = "REGISTER_SUCCESS"
        )

        viewModel.registerUser()
        advanceUntilIdle()

        assertTrue(viewModel.registerSuccess)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.registerError)
    }

    @Test
    fun `registerUser with network error should stop loading and not succeed`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } throws IOException()

        viewModel.registerUser()
        advanceUntilIdle()

        assertFalse(viewModel.registerSuccess)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.network_error)
    }

    @Test
    fun `registerUser with http error should stop loading and not succeed`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } throws httpError("INVALID_ARGUMENTS_EMAILALREADYEXIST")

        viewModel.registerUser()
        advanceUntilIdle()

        assertFalse(viewModel.registerSuccess)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.email_already_exist)
    }

    @Test
    fun `registerUser with invalid email from api should set email error message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } throws httpError("INVALID_ARGUMENTS_EMAIL")

        viewModel.registerUser()
        advanceUntilIdle()

        assertErrorResId(R.string.email_error)
    }

    @Test
    fun `registerUser with invalid password from api should set password error message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } throws httpError("INVALID_ARGUMENTS_PASSWORD")

        viewModel.registerUser()
        advanceUntilIdle()

        assertErrorResId(R.string.password_error)
    }

    @Test
    fun `registerUser with internal email error should set internal error email message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } throws httpError("INTERNAL_ERROR_EMAIL")

        viewModel.registerUser()
        advanceUntilIdle()

        assertErrorResId(R.string.internal_error_email)
    }

    @Test
    fun `registerUser with unknown http error should set unknown error message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { registerApi.register(any()) } throws httpError("ANYTHING_ELSE")

        viewModel.registerUser()
        advanceUntilIdle()

        assertErrorResId(R.string.unknown_error)
    }
}