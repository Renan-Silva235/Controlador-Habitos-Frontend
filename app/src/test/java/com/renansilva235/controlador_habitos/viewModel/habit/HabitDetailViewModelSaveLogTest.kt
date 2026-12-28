package com.renansilva235.controlador_habitos.viewModel.habit

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.DailyLogApi
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.api.StatisticsApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.DailyLogResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.StatisticsSummaryResponse
import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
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
import java.time.LocalDate
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class HabitDetailViewModelSaveLogTest {

    private lateinit var habitApi: HabitApi
    private lateinit var dailyLogApi: DailyLogApi
    private lateinit var statisticsApi: StatisticsApi
    private lateinit var viewModel: HabitDetailViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val habitId = "habit-1"
    private val today = LocalDate.now()
    private val summary = StatisticsSummaryResponse(12, 21, 114, 29, 10)
    private val existingLog = DailyLogResponse("log-1", today.toString(), DailyLogStatus.TRANQUILO)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        habitApi = mockk()
        dailyLogApi = mockk()
        statisticsApi = mockk()
        viewModel = HabitDetailViewModel(habitApi, dailyLogApi, statisticsApi, habitId)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun httpError(): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), "ERROR")
        return HttpException(Response.error<HabitResponse>(500, errorBody))
    }

    private fun TestScope.loadAllWithLogs(logs: List<DailyLogResponse>) {
        val createdAt = YearMonth.now().atDay(1).atTime(10, 0).toString()
        coEvery { habitApi.findById(habitId) } returns HabitResponse(habitId, "Redes sociais", createdAt, false)
        coEvery { statisticsApi.summary(habitId) } returns summary
        coEvery { dailyLogApi.listByMonth(any(), any()) } returns logs

        viewModel.loadAll()
        advanceUntilIdle()
    }

    @Test
    fun `saveLog without existing log should create it and call onSuccess`() = runTest(testDispatcher) {
        loadAllWithLogs(emptyList())
        val created = DailyLogResponse("log-2", today.toString(), DailyLogStatus.DIFICULDADE)
        coEvery { dailyLogApi.create(any(), any()) } returns created
        var saved = false

        viewModel.saveLog(today, DailyLogStatus.DIFICULDADE) { saved = true }
        advanceUntilIdle()

        coVerify(exactly = 1) {
            dailyLogApi.create(
                habitId,
                match { it.date == today.toString() && it.status == DailyLogStatus.DIFICULDADE }
            )
        }
        coVerify(exactly = 0) { dailyLogApi.update(any(), any(), any()) }
        assertTrue(saved)
        assertFalse(viewModel.isSaving)
    }

    @Test
    fun `saveLog without existing log should not show updated message`() = runTest(testDispatcher) {
        loadAllWithLogs(emptyList())
        coEvery { dailyLogApi.create(any(), any()) } returns existingLog

        viewModel.saveLog(today, DailyLogStatus.TRANQUILO) {}
        advanceUntilIdle()

        assertFalse(viewModel.showLogUpdatedMessage)
    }

    @Test
    fun `saveLog with existing log and different status should update it`() = runTest(testDispatcher) {
        loadAllWithLogs(listOf(existingLog))
        coEvery { dailyLogApi.update(any(), any(), any()) } returns
                existingLog.copy(status = DailyLogStatus.RECAIDA)
        var saved = false

        viewModel.saveLog(today, DailyLogStatus.RECAIDA) { saved = true }
        advanceUntilIdle()

        coVerify(exactly = 1) {
            dailyLogApi.update(habitId, "log-1", match { it.status == DailyLogStatus.RECAIDA })
        }
        coVerify(exactly = 0) { dailyLogApi.create(any(), any()) }
        assertTrue(saved)
    }

    @Test
    fun `saveLog with existing log and different status should show updated message`() = runTest(testDispatcher) {
        loadAllWithLogs(listOf(existingLog))
        coEvery { dailyLogApi.update(any(), any(), any()) } returns
                existingLog.copy(status = DailyLogStatus.RECAIDA)

        viewModel.saveLog(today, DailyLogStatus.RECAIDA) {}
        advanceUntilIdle()

        assertTrue(viewModel.showLogUpdatedMessage)
    }

    @Test
    fun `saveLog with same status should not call the api and call onSuccess`() = runTest(testDispatcher) {
        loadAllWithLogs(listOf(existingLog))
        var saved = false

        viewModel.saveLog(today, DailyLogStatus.TRANQUILO) { saved = true }
        advanceUntilIdle()

        coVerify(exactly = 0) { dailyLogApi.create(any(), any()) }
        coVerify(exactly = 0) { dailyLogApi.update(any(), any(), any()) }
        assertTrue(saved)
        assertFalse(viewModel.showLogUpdatedMessage)
    }

    @Test
    fun `saveLog should reload summary and logs after saving`() = runTest(testDispatcher) {
        loadAllWithLogs(emptyList())
        coEvery { dailyLogApi.create(any(), any()) } returns existingLog
        val newSummary = StatisticsSummaryResponse(13, 21, 115, 29, 10)
        coEvery { statisticsApi.summary(habitId) } returns newSummary
        coEvery { dailyLogApi.listByMonth(any(), any()) } returns listOf(existingLog)

        viewModel.saveLog(today, DailyLogStatus.TRANQUILO) {}
        advanceUntilIdle()

        assertEquals(newSummary, viewModel.summary)
        assertEquals(listOf(existingLog), viewModel.logs)
    }

    @Test
    fun `saveLog with http error should set unknown error and not call onSuccess`() = runTest(testDispatcher) {
        loadAllWithLogs(emptyList())
        coEvery { dailyLogApi.create(any(), any()) } throws httpError()
        var saved = false

        viewModel.saveLog(today, DailyLogStatus.TRANQUILO) { saved = true }
        advanceUntilIdle()

        val error = viewModel.saveError
        assertTrue(error is StringValue.StringResource)
        assertEquals(R.string.unknown_error, (error as StringValue.StringResource).resId)
        assertFalse(saved)
        assertFalse(viewModel.isSaving)
    }

    @Test
    fun `saveLog with network error should set network error and not call onSuccess`() = runTest(testDispatcher) {
        loadAllWithLogs(emptyList())
        coEvery { dailyLogApi.create(any(), any()) } throws IOException()
        var saved = false

        viewModel.saveLog(today, DailyLogStatus.TRANQUILO) { saved = true }
        advanceUntilIdle()

        val error = viewModel.saveError
        assertTrue(error is StringValue.StringResource)
        assertEquals(R.string.network_error, (error as StringValue.StringResource).resId)
        assertFalse(saved)
        assertFalse(viewModel.isSaving)
    }

    @Test
    fun `clearLogUpdatedMessage should hide the updated message`() = runTest(testDispatcher) {
        loadAllWithLogs(listOf(existingLog))
        coEvery { dailyLogApi.update(any(), any(), any()) } returns
                existingLog.copy(status = DailyLogStatus.RECAIDA)
        viewModel.saveLog(today, DailyLogStatus.RECAIDA) {}
        advanceUntilIdle()

        viewModel.clearLogUpdatedMessage()

        assertFalse(viewModel.showLogUpdatedMessage)
    }
}