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
class EditHabitViewModelTest {

    private lateinit var habitApi: HabitApi
    private lateinit var viewModel: EditHabitViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val habitId = "habit-1"
    private val habit = HabitResponse(habitId, "Redes sociais", "2026-06-01T10:00:00", false)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        habitApi = mockk()
        viewModel = EditHabitViewModel(habitApi, habitId)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun httpError(): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), "ERROR")
        return HttpException(Response.error<HabitResponse>(500, errorBody))
    }

    private fun assertLoadErrorResId(expected: Int) {
        val error = viewModel.loadError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    private fun assertUpdateErrorResId(expected: Int) {
        val error = viewModel.updateError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    @Test
    fun `initial state should be empty`() {
        assertEquals("", viewModel.name)
        assertFalse(viewModel.nameError)
        assertFalse(viewModel.nameRequiredError)
        assertFalse(viewModel.isLoadingHabit)
        assertFalse(viewModel.isSaving)
        assertFalse(viewModel.updateSuccess)
        assertEquals(StringValue.Empty, viewModel.loadError)
        assertEquals(StringValue.Empty, viewModel.updateError)
    }

    @Test
    fun `loadHabit with success should fill name with current habit name`() = runTest(testDispatcher) {
        coEvery { habitApi.findById(habitId) } returns habit

        viewModel.loadHabit()
        advanceUntilIdle()

        assertEquals("Redes sociais", viewModel.name)
        assertFalse(viewModel.isLoadingHabit)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }

    @Test
    fun `loadHabit with http error should set unknown error and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.findById(habitId) } throws httpError()

        viewModel.loadHabit()
        advanceUntilIdle()

        assertEquals("", viewModel.name)
        assertFalse(viewModel.isLoadingHabit)
        assertLoadErrorResId(R.string.unknown_error)
    }

    @Test
    fun `loadHabit with network error should set network error and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.findById(habitId) } throws IOException()

        viewModel.loadHabit()
        advanceUntilIdle()

        assertEquals("", viewModel.name)
        assertFalse(viewModel.isLoadingHabit)
        assertLoadErrorResId(R.string.network_error)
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
        viewModel.name = "Uso de redes sociais"
        assertTrue(viewModel.validateForm())
        assertFalse(viewModel.nameError)
    }

    @Test
    fun `saveHabit with invalid form should not call api`() = runTest(testDispatcher) {
        viewModel.saveHabit()
        advanceUntilIdle()

        coVerify(exactly = 0) { habitApi.update(any(), any()) }
        assertFalse(viewModel.updateSuccess)
    }

    @Test
    fun `saveHabit with success should set updateSuccess`() = runTest(testDispatcher) {
        viewModel.name = "Uso de redes sociais"
        coEvery { habitApi.update(any(), any()) } returns habit

        viewModel.saveHabit()
        advanceUntilIdle()

        assertTrue(viewModel.updateSuccess)
        assertFalse(viewModel.isSaving)
        assertEquals(StringValue.Empty, viewModel.updateError)
    }

    @Test
    fun `saveHabit should send habit id and trimmed name`() = runTest(testDispatcher) {
        viewModel.name = "  Uso de redes sociais  "
        coEvery { habitApi.update(any(), any()) } returns habit

        viewModel.saveHabit()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            habitApi.update(habitId, match { it.name == "Uso de redes sociais" })
        }
    }

    @Test
    fun `saveHabit with http error should set unknown error and not succeed`() = runTest(testDispatcher) {
        viewModel.name = "Uso de redes sociais"
        coEvery { habitApi.update(any(), any()) } throws httpError()

        viewModel.saveHabit()
        advanceUntilIdle()

        assertFalse(viewModel.updateSuccess)
        assertFalse(viewModel.isSaving)
        assertUpdateErrorResId(R.string.unknown_error)
    }

    @Test
    fun `saveHabit with network error should set network error and not succeed`() = runTest(testDispatcher) {
        viewModel.name = "Uso de redes sociais"
        coEvery { habitApi.update(any(), any()) } throws IOException()

        viewModel.saveHabit()
        advanceUntilIdle()

        assertFalse(viewModel.updateSuccess)
        assertFalse(viewModel.isSaving)
        assertUpdateErrorResId(R.string.network_error)
    }

    @Test
    fun `clearFields should reset all fields`() {
        viewModel.name = "Redes sociais"
        viewModel.nameError = true
        viewModel.nameRequiredError = true
        viewModel.updateSuccess = true

        viewModel.clearFields()

        assertEquals("", viewModel.name)
        assertFalse(viewModel.nameError)
        assertFalse(viewModel.nameRequiredError)
        assertFalse(viewModel.updateSuccess)
        assertEquals(StringValue.Empty, viewModel.updateError)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }
}