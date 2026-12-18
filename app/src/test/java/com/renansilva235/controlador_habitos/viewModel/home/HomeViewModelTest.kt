package com.renansilva235.controlador_habitos.viewModel.home

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.enums.HabitSortOrder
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
import org.junit.Assert.assertNull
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
class HomeViewModelTest {

    private lateinit var habitApi: HabitApi
    private lateinit var viewModel: HomeViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val habits = listOf(
        HabitResponse("1", "Redes sociais", "2026-06-01T10:00:00", false),
        HabitResponse("2", "Cigarro", "2026-06-02T10:00:00", false),
        HabitResponse("3", "Roer unhas", "2026-06-03T10:00:00", false)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        habitApi = mockk()
        viewModel = HomeViewModel(habitApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun httpError(): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), "ERROR")
        return HttpException(Response.error<List<HabitResponse>>(500, errorBody))
    }

    private fun assertErrorResId(expected: Int) {
        val error = viewModel.loadError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    private fun assertArchiveErrorResId(expected: Int) {
        val error = viewModel.archiveError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }


    @Test
    fun `initial state should be empty`() {
        assertTrue(viewModel.habits.isEmpty())
        assertEquals("", viewModel.searchQuery)
        assertEquals(HabitSortOrder.RECENT, viewModel.sortOrder)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loadError)
        assertFalse(viewModel.isArchiving)
        assertNull(viewModel.archivedHabitName)
        assertEquals(StringValue.Empty, viewModel.archiveError)
    }

    @Test
    fun `loadHabits with success should fill habits and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits

        viewModel.loadHabits()
        advanceUntilIdle()

        assertEquals(habits, viewModel.habits)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }

    @Test
    fun `loadHabits with default order should send null sort param`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits

        viewModel.loadHabits()
        advanceUntilIdle()

        coVerify(exactly = 1) { habitApi.list(null) }
    }

    @Test
    fun `changeSortOrder should update order and reload with its param`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits

        viewModel.changeSortOrder(HabitSortOrder.AZ)
        advanceUntilIdle()

        assertEquals(HabitSortOrder.AZ, viewModel.sortOrder)
        coVerify(exactly = 1) { habitApi.list("az") }
    }

    @Test
    fun `loadHabits with http error should set unknown error and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } throws httpError()

        viewModel.loadHabits()
        advanceUntilIdle()

        assertTrue(viewModel.habits.isEmpty())
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.unknown_error)
    }

    @Test
    fun `loadHabits with network error should set network error and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } throws IOException()

        viewModel.loadHabits()
        advanceUntilIdle()

        assertTrue(viewModel.habits.isEmpty())
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.network_error)
    }

    @Test
    fun `filteredHabits with blank search should return all habits`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.searchQuery = "   "

        assertEquals(habits, viewModel.filteredHabits)
    }

    @Test
    fun `filteredHabits should ignore case`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.searchQuery = "CIGARRO"

        assertEquals(listOf(habits[1]), viewModel.filteredHabits)
    }

    @Test
    fun `filteredHabits should find term in any part of the name`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.searchQuery = "sociais"

        assertEquals(listOf(habits[0]), viewModel.filteredHabits)
    }

    @Test
    fun `filteredHabits with no match should return empty list`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.searchQuery = "meditação"

        assertTrue(viewModel.filteredHabits.isEmpty())
    }

    @Test
    fun `clearSearch should reset search query`() {
        viewModel.searchQuery = "cigarro"

        viewModel.clearSearch()

        assertEquals("", viewModel.searchQuery)
    }

    @Test
    fun `archiveHabit with success should remove habit from list and set archived name`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        coEvery { habitApi.archive(any()) } returns habits[1].copy(archived = true)
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.archiveHabit(habits[1])
        advanceUntilIdle()

        assertEquals(listOf(habits[0], habits[2]), viewModel.habits)
        assertEquals("Cigarro", viewModel.archivedHabitName)
        assertFalse(viewModel.isArchiving)
        assertEquals(StringValue.Empty, viewModel.archiveError)
    }

    @Test
    fun `archiveHabit should call api with the habit id`() = runTest(testDispatcher) {
        coEvery { habitApi.archive(any()) } returns habits[0].copy(archived = true)

        viewModel.archiveHabit(habits[0])
        advanceUntilIdle()

        coVerify(exactly = 1) { habitApi.archive("1") }
    }

    @Test
    fun `archiveHabit with http error should keep list and set unknown error`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        coEvery { habitApi.archive(any()) } throws httpError()
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.archiveHabit(habits[1])
        advanceUntilIdle()

        assertEquals(habits, viewModel.habits)
        assertNull(viewModel.archivedHabitName)
        assertFalse(viewModel.isArchiving)
        assertArchiveErrorResId(R.string.unknown_error)
    }

    @Test
    fun `archiveHabit with network error should keep list and set network error`() = runTest(testDispatcher) {
        coEvery { habitApi.list(any()) } returns habits
        coEvery { habitApi.archive(any()) } throws IOException()
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.archiveHabit(habits[1])
        advanceUntilIdle()

        assertEquals(habits, viewModel.habits)
        assertNull(viewModel.archivedHabitName)
        assertFalse(viewModel.isArchiving)
        assertArchiveErrorResId(R.string.network_error)
    }

    @Test
    fun `clearArchivedMessage should reset archived habit name`() = runTest(testDispatcher) {
        coEvery { habitApi.archive(any()) } returns habits[0].copy(archived = true)
        viewModel.archiveHabit(habits[0])
        advanceUntilIdle()

        viewModel.clearArchivedMessage()

        assertNull(viewModel.archivedHabitName)
    }
}