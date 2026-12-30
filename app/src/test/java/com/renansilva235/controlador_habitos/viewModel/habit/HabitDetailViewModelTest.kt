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
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class HabitDetailViewModelTest {

    private lateinit var habitApi: HabitApi
    private lateinit var dailyLogApi: DailyLogApi
    private lateinit var statisticsApi: StatisticsApi
    private lateinit var viewModel: HabitDetailViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val habitId = "habit-1"
    private val summary = StatisticsSummaryResponse(12, 21, 114, 29, 10)
    private val logs = listOf(
        DailyLogResponse("l1", "2026-11-01", DailyLogStatus.RECAIDA),
        DailyLogResponse("l2", "2026-11-02", DailyLogStatus.TRANQUILO)
    )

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

    private fun habitCreatedMonthsAgo(monthsAgo: Long): HabitResponse {
        val createdAt = YearMonth.now().minusMonths(monthsAgo).atDay(1).atTime(10, 0).toString()
        return HabitResponse(habitId, "Redes sociais", createdAt, false)
    }

    private fun httpError(): HttpException {
        val errorBody = ResponseBody.create(MediaType.parse("application/json"), "ERROR")
        return HttpException(Response.error<HabitResponse>(500, errorBody))
    }

    private fun assertErrorResId(expected: Int) {
        val error = viewModel.loadError
        assertTrue(error is StringValue.StringResource)
        assertEquals(expected, (error as StringValue.StringResource).resId)
    }

    private fun TestScope.loadAllWithHabitCreatedMonthsAgo(monthsAgo: Long) {
        coEvery { habitApi.findById(habitId) } returns habitCreatedMonthsAgo(monthsAgo)
        coEvery { statisticsApi.summary(habitId) } returns summary
        coEvery { dailyLogApi.listByMonth(any(), any()) } returns logs

        viewModel.loadAll()
        advanceUntilIdle()
    }

    @Test
    fun `initial state should be empty`() {
        assertNull(viewModel.habit)
        assertNull(viewModel.summary)
        assertTrue(viewModel.logs.isEmpty())
        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }

    @Test
    fun `loadAll with success should fill habit summary and logs`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        assertEquals(habitCreatedMonthsAgo(3), viewModel.habit)
        assertEquals(summary, viewModel.summary)
        assertEquals(logs, viewModel.logs)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }

    @Test
    fun `loadAll should request logs of the current month`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        coVerify(exactly = 1) { dailyLogApi.listByMonth(habitId, YearMonth.now().toString()) }
    }

    @Test
    fun `loadAll with http error should set unknown error and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.findById(habitId) } throws httpError()

        viewModel.loadAll()
        advanceUntilIdle()

        assertNull(viewModel.habit)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.unknown_error)
    }

    @Test
    fun `loadAll with network error should set network error and stop loading`() = runTest(testDispatcher) {
        coEvery { habitApi.findById(habitId) } throws IOException()

        viewModel.loadAll()
        advanceUntilIdle()

        assertNull(viewModel.habit)
        assertFalse(viewModel.isLoading)
        assertErrorResId(R.string.network_error)
    }

    @Test
    fun `firstMonth should be the month the habit was created`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        assertEquals(YearMonth.now().minusMonths(3), viewModel.firstMonth)
    }

    @Test
    fun `canGoPrevious should be false when habit was created this month`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(0)

        assertFalse(viewModel.canGoPrevious)
    }

    @Test
    fun `canGoPrevious should be true when habit is older than this month`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        assertTrue(viewModel.canGoPrevious)
    }

    @Test
    fun `canGoNext should be false in the current month`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        assertFalse(viewModel.canGoNext)
    }

    @Test
    fun `goToPreviousMonth should move one month back and load its logs`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        viewModel.goToPreviousMonth()
        advanceUntilIdle()

        val expected = YearMonth.now().minusMonths(1)
        assertEquals(expected, viewModel.selectedMonth)
        coVerify(exactly = 1) { dailyLogApi.listByMonth(habitId, expected.toString()) }
    }

    @Test
    fun `goToPreviousMonth at the creation month should do nothing`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(0)

        viewModel.goToPreviousMonth()
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 1) { dailyLogApi.listByMonth(any(), any()) }
    }

    @Test
    fun `goToNextMonth should move one month forward and load its logs`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)
        viewModel.goToPreviousMonth()
        advanceUntilIdle()

        viewModel.goToNextMonth()
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 2) { dailyLogApi.listByMonth(habitId, YearMonth.now().toString()) }
    }

    @Test
    fun `goToNextMonth at the current month should do nothing`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        viewModel.goToNextMonth()
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 1) { dailyLogApi.listByMonth(any(), any()) }
    }

    @Test
    fun `selectMonth with valid month should select it and load its logs`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        val target = YearMonth.now().minusMonths(2)
        viewModel.selectMonth(target)
        advanceUntilIdle()

        assertEquals(target, viewModel.selectedMonth)
        coVerify(exactly = 1) { dailyLogApi.listByMonth(habitId, target.toString()) }
    }

    @Test
    fun `selectMonth before the creation month should be ignored`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        viewModel.selectMonth(YearMonth.now().minusMonths(4))
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 1) { dailyLogApi.listByMonth(any(), any()) }
    }

    @Test
    fun `selectMonth after the current month should be ignored`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        viewModel.selectMonth(YearMonth.now().plusMonths(1))
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 1) { dailyLogApi.listByMonth(any(), any()) }
    }

    @Test
    fun `loadMonthLogs with network error should set network error`() = runTest(testDispatcher) {
        coEvery { dailyLogApi.listByMonth(any(), any()) } throws IOException()

        viewModel.loadMonthLogs()
        advanceUntilIdle()

        assertErrorResId(R.string.network_error)
    }
}