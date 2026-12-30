package com.renansilva235.controlador_habitos.viewModel.statistics

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.api.StatisticsApi
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.MonthStatisticsResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.StatisticsSummaryResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.WeekStatisticsResponse
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDateTime
import java.time.YearMonth

class StatisticsViewModel(
    private val habitApi: HabitApi,
    private val statisticsApi: StatisticsApi,
    private val habitId: String
) : ViewModel() {
    var habit by mutableStateOf<HabitResponse?>(null)
    var summary by mutableStateOf<StatisticsSummaryResponse?>(null)
    var weeks by mutableStateOf<List<WeekStatisticsResponse>>(emptyList())
    var months by mutableStateOf<List<MonthStatisticsResponse>>(emptyList())
    var selectedMonth by mutableStateOf(YearMonth.now())

    var isLoading by mutableStateOf(false)
    var loadError by mutableStateOf<StringValue>(StringValue.Empty)

    val firstMonth: YearMonth
        get() = habit?.let { YearMonth.from(LocalDateTime.parse(it.createdAt)) } ?: YearMonth.now()

    val availableMonths: List<YearMonth>
        get() {
            val current = YearMonth.now()
            val earliest = maxOf(firstMonth, current.minusMonths(5))
            return generateSequence(earliest) { it.plusMonths(1) }
                .takeWhile { !it.isAfter(current) }
                .toList()
        }

    fun loadAll() {
        viewModelScope.launch {
            isLoading = true
            loadError = StringValue.Empty

            try {
                habit = habitApi.findById(habitId)
                summary = statisticsApi.summary(habitId)
                weeks = statisticsApi.weekly(habitId, selectedMonth.toString())
                months = statisticsApi.monthly(habitId)
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun selectMonth(month: YearMonth) {
        if (month !in availableMonths) return
        selectedMonth = month
        loadWeeks()
    }

    private fun loadWeeks() {
        viewModelScope.launch {
            loadError = StringValue.Empty

            try {
                weeks = statisticsApi.weekly(habitId, selectedMonth.toString())
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            }
        }
    }
}