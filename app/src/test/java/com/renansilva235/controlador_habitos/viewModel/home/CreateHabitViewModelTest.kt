package com.renansilva235.controlador_habitos.viewModel.home

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class CreateHabitViewModelTest {

    private lateinit var habitApi: HabitApi
    private lateinit var viewModel: CreateHabitViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val createdHabit = HabitResponse("1", "Cigarro", "2026-06-01T10:00:00", false)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        habitApi = mockk()
        viewModel = CreateHabitViewModel(habitApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun httpError(): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), "ERROR")
        return HttpException(Response.error<HabitResponse>(500, errorBody))
    }

    private fun assertErrorResId(expected: Int) {
        val error = viewModel.createError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    @Test
    fun `initial state should be empty`() {
        assertEquals("", viewModel.name)
        assertFalse(viewModel.nameError)
        assertFalse(viewModel.nameRequiredError)
        assertFalse(viewModel.isLoading)
        assertFalse(viewModel.createSuccess)
        assertEquals(StringValue.Empty, viewModel.createError)
    }

    @Test
    fun `blank name should be invalid`() {
        viewModel.name = "   "
        assertFalse(viewModel.isNameValid())
    }

    @Test
    fun `name with 1 character should be valid`() {
        viewModel.name = "A"
        assertTrue(viewModel.isNameValid())
    }

    @Test
    fun `name with 100 characters should be valid`() {
        viewModel.name = "a".repeat(100)
        assertTrue(viewModel.isNameValid())
    }

    @Test
    fun `name with more than 100 characters should be invalid`() {
        viewModel.name = "a".repeat(101)
        assertFalse(viewModel.isNameValid())
    }

    @Test
    fun `validateForm with empty name should return false and set required error`() {
        assertFalse(viewModel.validateForm())
        assertTrue(viewModel.nameError)
        assertTrue(viewModel.nameRequiredError)
    }

    @Test
    fun `validateForm with valid name should return true`() {
        viewModel.name = "Cigarro"
        assertTrue(viewModel.validateForm())
        assertFalse(viewModel.nameError)
    }

    @Test
    fun `createHabit with invalid form should not call api`() = runTest(testDispatcher) {
        viewModel.createHabit()
        advanceUntilIdle()

        coVerify(exactly = 0) { habitApi.create(any()) }
        assertFalse(viewModel.createSuccess)
    }

    @Test
    fun `createHabit with success should set createSuccess`() = runTest(testDispatcher) {
        viewModel.name = "Cigarro"
        coEvery { habitApi.create(any()) } returns createdHabit

        viewModel.createHabit()
        advanceUntilIdle()

        assertTrue(viewModel.createSuccess)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.createError)
    }

    @Test
    fun `createHabit should send trimmed name`() = runTest(testDispatcher) {
        viewModel.name = "  Cigarro  "
        coEvery { habitApi.create(any()) } returns createdHabit

        viewModel.createHabit()
        advanceUntilIdle()

        coVerify(exactly = 1) { habitApi.create(match { it.name == "Cigarro" }) }
    }

    @Test
    fun `createHabit with http error should set unknown error and not succeed`() = runTest(testDispatcher) {
        viewModel.name = "Cigarro"
        coEvery { habitApi.create(any()) } throws httpError()

        viewModel.createHabit()
        advanceUntilIdle()

        assertFalse(viewModel.createSuccess)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.unknown_error)
    }

    @Test
    fun `createHabit with network error should set network error and not succeed`() = runTest(testDispatcher) {
        viewModel.name = "Cigarro"
        coEvery { habitApi.create(any()) } throws IOException()

        viewModel.createHabit()
        advanceUntilIdle()

        assertFalse(viewModel.createSuccess)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.network_error)
    }

    @Test
    fun `clearFields should reset all fields`() {
        viewModel.name = "Cigarro"
        viewModel.nameError = true
        viewModel.nameRequiredError = true
        viewModel.createSuccess = true

        viewModel.clearFields()

        assertEquals("", viewModel.name)
        assertFalse(viewModel.nameError)
        assertFalse(viewModel.nameRequiredError)
        assertFalse(viewModel.createSuccess)
        assertEquals(StringValue.Empty, viewModel.createError)
    }
}