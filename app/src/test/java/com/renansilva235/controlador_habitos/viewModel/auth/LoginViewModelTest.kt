package com.renansilva235.controlador_habitos.viewModel.auth

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.LoginApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.LoginResponse
import com.renansilva235.controlador_habitos.security.TokenStorage
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var loginApi: LoginApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var viewModel: LoginViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        loginApi = mockk()
        tokenStorage = mockk(relaxed = true)
        viewModel = LoginViewModel(tokenStorage, loginApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillValidForm() {
        viewModel.email = "Renan@Email.com"
        viewModel.password = "123456"
    }

    private fun httpError(body: String): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), body)
        return HttpException(Response.error<LoginResponse>(400, errorBody))
    }

    private fun assertErrorResId(expected: Int) {
        val error = viewModel.loginError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    @Test
    fun `initial state should be empty`() {
        assertEquals("", viewModel.email)
        assertEquals("", viewModel.password)
        assertFalse(viewModel.rememberMe)
        assertFalse(viewModel.isLoading)
        assertFalse(viewModel.loginSuccess)
        assertFalse(viewModel.emailNotVerified)
        assertEquals(StringValue.Empty, viewModel.loginError)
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
        fillValidForm()
        assertTrue(viewModel.validateForm())
    }

    @Test
    fun `validateForm with empty fields should return false and set required errors`() {
        assertFalse(viewModel.validateForm())
        assertTrue(viewModel.emailRequiredError)
        assertTrue(viewModel.passwordRequiredError)
    }

    @Test
    fun `login with invalid form should not call api`() = runTest(testDispatcher) {
        viewModel.login()
        advanceUntilIdle()

        coVerify(exactly = 0) { loginApi.login(any()) }
        assertFalse(viewModel.loginSuccess)
    }

    @Test
    fun `login with success response should set loginSuccess`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } returns LoginResponse(
            accessToken = "access",
            refreshToken = "refresh"
        )

        viewModel.login()
        advanceUntilIdle()

        assertTrue(viewModel.loginSuccess)
        assertFalse(viewModel.emailNotVerified)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loginError)
    }

    @Test
    fun `login with success response should save tokens`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } returns LoginResponse(
            accessToken = "access",
            refreshToken = "refresh"
        )

        viewModel.login()
        advanceUntilIdle()

        verify(exactly = 1) { tokenStorage.saveTokens("access", "refresh") }
    }

    @Test
    fun `login with error should not save tokens`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } throws httpError("UNAUTHORIZED_LOGIN")

        viewModel.login()
        advanceUntilIdle()

        verify(exactly = 0) { tokenStorage.saveTokens(any(), any()) }
    }

    @Test
    fun `login should send email in lowercase and password as typed`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } returns LoginResponse(
            accessToken = "access",
            refreshToken = "refresh"
        )

        viewModel.login()
        advanceUntilIdle()

        coVerify {
            loginApi.login(match { it.email == "renan@email.com" && it.password == "123456" })
        }
    }

    @Test
    fun `login with email not verified should set emailNotVerified`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } throws httpError("EMAIL_NOT_VERIFIED")

        viewModel.login()
        advanceUntilIdle()

        assertTrue(viewModel.emailNotVerified)
        assertFalse(viewModel.loginSuccess)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loginError)
    }

    @Test
    fun `login with wrong credentials should set login error message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } throws httpError("UNAUTHORIZED_LOGIN")

        viewModel.login()
        advanceUntilIdle()

        assertFalse(viewModel.loginSuccess)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.login_error)
    }

    @Test
    fun `login with too many attempts should set too many attempts message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } throws httpError("TOO_MANY_ATTEMPTS")

        viewModel.login()
        advanceUntilIdle()

        assertFalse(viewModel.loginSuccess)
        assertErrorResId(R.string.too_many_login_attempts)
    }

    @Test
    fun `login with unknown http error should set unknown error message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } throws httpError("ANYTHING_ELSE")

        viewModel.login()
        advanceUntilIdle()

        assertErrorResId(R.string.unknown_error)
    }

    @Test
    fun `login with network error should stop loading and set network error message`() = runTest(testDispatcher) {
        fillValidForm()
        coEvery { loginApi.login(any()) } throws IOException()

        viewModel.login()
        advanceUntilIdle()

        assertFalse(viewModel.loginSuccess)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.network_error)
    }

    @Test
    fun `clearFields should reset all fields`() {
        fillValidForm()
        viewModel.rememberMe = true
        viewModel.loginSuccess = true
        viewModel.emailNotVerified = true

        viewModel.clearFields()

        assertEquals("", viewModel.email)
        assertEquals("", viewModel.password)
        assertFalse(viewModel.rememberMe)
        assertFalse(viewModel.loginSuccess)
        assertFalse(viewModel.emailNotVerified)
        assertEquals(StringValue.Empty, viewModel.loginError)
    }
}