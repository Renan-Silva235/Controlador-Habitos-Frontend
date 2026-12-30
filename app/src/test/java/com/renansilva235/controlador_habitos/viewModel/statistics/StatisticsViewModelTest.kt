package com.renansilva235.controlador_habitos.viewModel.statistics

import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.api.StatisticsApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.MonthStatisticsResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.StatisticsSummaryResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.WeekStatisticsResponse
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
class StatisticsViewModelTest {

    private lateinit var habitApi: HabitApi
    private lateinit var statisticsApi: StatisticsApi
    private lateinit var viewModel: StatisticsViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val habitId = "habit-1"
    private val summary = StatisticsSummaryResponse(12, 21, 114, 29, 10)
    private val weeks = listOf(
        WeekStatisticsResponse("2026-11-01", "2026-11-07", 5, 1, 1),
        WeekStatisticsResponse("2026-11-08", "2026-11-14", 6, 1, 0)
    )
    private val months = listOf(
        MonthStatisticsResponse("2026-10", 20, 5, 2),
        MonthStatisticsResponse("2026-11", 11, 2, 1)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        habitApi = mockk()
        statisticsApi = mockk()
        viewModel = StatisticsViewModel(habitApi, statisticsApi, habitId)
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
        coEvery { statisticsApi.weekly(any(), any()) } returns weeks
        coEvery { statisticsApi.monthly(habitId) } returns months

        viewModel.loadAll()
        advanceUntilIdle()
    }

    @Test
    fun `initial state should be empty`() {
        assertNull(viewModel.habit)
        assertNull(viewModel.summary)
        assertTrue(viewModel.weeks.isEmpty())
        assertTrue(viewModel.months.isEmpty())
        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }

    @Test
    fun `loadAll with success should fill habit summary weeks and months`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        assertEquals(habitCreatedMonthsAgo(3), viewModel.habit)
        assertEquals(summary, viewModel.summary)
        assertEquals(weeks, viewModel.weeks)
        assertEquals(months, viewModel.months)
        assertFalse(viewModel.isLoading)
        assertEquals(StringValue.Empty, viewModel.loadError)
    }

    @Test
    fun `loadAll should request weeks of the current month`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        coVerify(exactly = 1) { statisticsApi.weekly(habitId, YearMonth.now().toString()) }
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
    fun `availableMonths should be limited to the last 6 months`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(10)

        val expected = (5 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
        assertEquals(expected, viewModel.availableMonths)
    }

    @Test
    fun `availableMonths should start at the creation month when habit is newer than 6 months`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(2)

        val expected = (2 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
        assertEquals(expected, viewModel.availableMonths)
    }

    @Test
    fun `availableMonths should have only the current month when habit was created this month`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(0)

        assertEquals(listOf(YearMonth.now()), viewModel.availableMonths)
    }

    @Test
    fun `selectMonth with valid month should select it and load its weeks`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        val target = YearMonth.now().minusMonths(2)
        viewModel.selectMonth(target)
        advanceUntilIdle()

        assertEquals(target, viewModel.selectedMonth)
        coVerify(exactly = 1) { statisticsApi.weekly(habitId, target.toString()) }
    }

    @Test
    fun `selectMonth before the available months should be ignored`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        viewModel.selectMonth(YearMonth.now().minusMonths(4))
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 1) { statisticsApi.weekly(any(), any()) }
    }

    @Test
    fun `selectMonth after the current month should be ignored`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)

        viewModel.selectMonth(YearMonth.now().plusMonths(1))
        advanceUntilIdle()

        assertEquals(YearMonth.now(), viewModel.selectedMonth)
        coVerify(exactly = 1) { statisticsApi.weekly(any(), any()) }
    }

    @Test
    fun `selectMonth with network error should set network error`() = runTest(testDispatcher) {
        loadAllWithHabitCreatedMonthsAgo(3)
        coEvery { statisticsApi.weekly(any(), any()) } throws IOException()

        viewModel.selectMonth(YearMonth.now().minusMonths(1))
        advanceUntilIdle()

        assertErrorResId(R.string.network_error)
    }
}