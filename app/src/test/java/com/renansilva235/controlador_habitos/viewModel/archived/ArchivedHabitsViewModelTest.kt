package com.renansilva235.controlador_habitos.viewModel.archived

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.ArchivedHabitResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ArchivedHabitsViewModelTest {

    private val habitApi = mockk<HabitApi>()
    private lateinit var viewModel: ArchivedHabitsViewModel

    private val socialMedia = archived("1", "Redes sociais")
    private val smoking = archived("2", "Cigarro")

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel = ArchivedHabitsViewModel(habitApi)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadHabits fills list on success`() = runTest {
        coEvery { habitApi.listArchived() } returns listOf(socialMedia, smoking)

        viewModel.loadHabits()
        advanceUntilIdle()

        assertEquals(listOf(socialMedia, smoking), viewModel.habits)
        assertEquals(StringValue.Empty, viewModel.loadError)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `loadHabits sets unknown error on http failure`() = runTest {
        val response = Response.error<List<ArchivedHabitResponse>>(500, ResponseBody.create(null, ""))
        coEvery { habitApi.listArchived() } throws HttpException(response)

        viewModel.loadHabits()
        advanceUntilIdle()

        assertEquals(emptyList<ArchivedHabitResponse>(), viewModel.habits)
        assertEquals(
            R.string.unknown_error,
            (viewModel.loadError as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `loadHabits sets network error on io failure`() = runTest {
        coEvery { habitApi.listArchived() } throws IOException()

        viewModel.loadHabits()
        advanceUntilIdle()

        assertEquals(
            R.string.network_error,
            (viewModel.loadError as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `restoreHabit removes habit from list and sets restored name`() = runTest {
        coEvery { habitApi.listArchived() } returns listOf(socialMedia, smoking)
        coEvery { habitApi.restore("1") } returns HabitResponse(
            id = "1",
            name = "Redes sociais",
            createdAt = "2026-06-01T00:00:00",
            archived = false
        )
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.restoreHabit(socialMedia)
        advanceUntilIdle()

        assertEquals(listOf(smoking), viewModel.habits)
        assertEquals("Redes sociais", viewModel.restoredHabitName)
        assertEquals(StringValue.Empty, viewModel.restoreError)
        assertFalse(viewModel.isRestoring)
    }

    @Test
    fun `restoreHabit keeps list and sets error on http failure`() = runTest {
        val response = Response.error<HabitResponse>(500, ResponseBody.create(null, ""))
        coEvery { habitApi.listArchived() } returns listOf(socialMedia, smoking)
        coEvery { habitApi.restore("1") } throws HttpException(response)
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.restoreHabit(socialMedia)
        advanceUntilIdle()

        assertEquals(listOf(socialMedia, smoking), viewModel.habits)
        assertNull(viewModel.restoredHabitName)
        assertEquals(
            R.string.unknown_error,
            (viewModel.restoreError as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isRestoring)
    }

    @Test
    fun `restoreHabit keeps list and sets network error on io failure`() = runTest {
        coEvery { habitApi.listArchived() } returns listOf(socialMedia, smoking)
        coEvery { habitApi.restore("1") } throws IOException()
        viewModel.loadHabits()
        advanceUntilIdle()

        viewModel.restoreHabit(socialMedia)
        advanceUntilIdle()

        assertEquals(listOf(socialMedia, smoking), viewModel.habits)
        assertNull(viewModel.restoredHabitName)
        assertEquals(
            R.string.network_error,
            (viewModel.restoreError as StringValue.StringResource).resId
        )
        assertFalse(viewModel.isRestoring)
    }

    @Test
    fun `clearRestoredMessage clears restored name`() = runTest {
        coEvery { habitApi.listArchived() } returns listOf(socialMedia)
        coEvery { habitApi.restore("1") } returns HabitResponse(
            id = "1",
            name = "Redes sociais",
            createdAt = "2026-06-01T00:00:00",
            archived = false
        )
        viewModel.loadHabits()
        advanceUntilIdle()
        viewModel.restoreHabit(socialMedia)
        advanceUntilIdle()

        viewModel.clearRestoredMessage()

        assertNull(viewModel.restoredHabitName)
    }

    private fun archived(id: String, name: String) = ArchivedHabitResponse(
        id = id,
        name = name,
        createdAt = "2026-06-01T00:00:00",
        archivedAt = "2026-11-14T10:00:00",
        longestStreak = 21,
        relapseCount = 10
    )
}