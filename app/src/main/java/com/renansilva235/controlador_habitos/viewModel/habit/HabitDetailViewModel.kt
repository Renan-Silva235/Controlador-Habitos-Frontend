package com.renansilva235.controlador_habitos.viewModel.habit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renansilva235.controlador_habitos.R
import com.renansilva235.controlador_habitos.data.remote.api.DailyLogApi
import com.renansilva235.controlador_habitos.data.remote.api.HabitApi
import com.renansilva235.controlador_habitos.data.remote.api.StatisticsApi
import com.renansilva235.controlador_habitos.data.remote.dto.request.CreateDailyLogRequest
import com.renansilva235.controlador_habitos.data.remote.dto.request.UpdateDailyLogRequest
import com.renansilva235.controlador_habitos.data.remote.dto.response.DailyLogResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.HabitResponse
import com.renansilva235.controlador_habitos.data.remote.dto.response.StatisticsSummaryResponse
import com.renansilva235.controlador_habitos.data.remote.enums.DailyLogStatus
import com.renansilva235.controlador_habitos.utils.localization.StringValue
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class HabitDetailViewModel(
    private val habitApi: HabitApi,
    private val dailyLogApi: DailyLogApi,
    private val statisticsApi: StatisticsApi,
    private val habitId: String
) : ViewModel() {
    var habit by mutableStateOf<HabitResponse?>(null)
    var summary by mutableStateOf<StatisticsSummaryResponse?>(null)
    var logs by mutableStateOf<List<DailyLogResponse>>(emptyList())
    var selectedMonth by mutableStateOf(YearMonth.now())

    var isLoading by mutableStateOf(false)
    var loadError by mutableStateOf<StringValue>(StringValue.Empty)

    var isSaving by mutableStateOf(false)
    var saveError by mutableStateOf<StringValue>(StringValue.Empty)
    var showLogUpdatedMessage by mutableStateOf(false)

    val firstMonth: YearMonth
        get() = habit?.let { YearMonth.from(LocalDateTime.parse(it.createdAt)) } ?: YearMonth.now()

    val currentMonth: YearMonth
        get() = YearMonth.now()

    val canGoPrevious: Boolean
        get() = selectedMonth.isAfter(firstMonth)

    val canGoNext: Boolean
        get() = selectedMonth.isBefore(currentMonth)

    fun loadAll() {
        viewModelScope.launch {
            isLoading = true
            loadError = StringValue.Empty

            try {
                habit = habitApi.findById(habitId)
                summary = statisticsApi.summary(habitId)
                logs = dailyLogApi.listByMonth(habitId, selectedMonth.toString())
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            } finally {
                isLoading = false
            }
        }
    }

    fun loadMonthLogs() {
        viewModelScope.launch {
            loadError = StringValue.Empty

            try {
                logs = dailyLogApi.listByMonth(habitId, selectedMonth.toString())
            } catch (error: HttpException) {
                loadError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                loadError = StringValue.StringResource(R.string.network_error)
            }
        }
    }

    fun goToPreviousMonth() {
        if (!canGoPrevious) return
        selectedMonth = selectedMonth.minusMonths(1)
        loadMonthLogs()
    }

    fun goToNextMonth() {
        if (!canGoNext) return
        selectedMonth = selectedMonth.plusMonths(1)
        loadMonthLogs()
    }

    fun selectMonth(month: YearMonth) {
        if (month.isBefore(firstMonth) || month.isAfter(currentMonth)) return
        selectedMonth = month
        loadMonthLogs()
    }

    fun saveLog(date: LocalDate, status: DailyLogStatus, onSuccess: () -> Unit) {
        val existingLog = logs.firstOrNull { it.date == date.toString() }

        if (existingLog?.status == status) {
            onSuccess()
            return
        }

        viewModelScope.launch {
            isSaving = true
            saveError = StringValue.Empty

            try {
                if (existingLog == null) {
                    dailyLogApi.create(habitId, CreateDailyLogRequest(date.toString(), status))
                } else {
                    dailyLogApi.update(habitId, existingLog.id, UpdateDailyLogRequest(status))
                }
                summary = statisticsApi.summary(habitId)
                logs = dailyLogApi.listByMonth(habitId, selectedMonth.toString())
                showLogUpdatedMessage = existingLog != null
                onSuccess()
            } catch (error: HttpException) {
                saveError = StringValue.StringResource(R.string.unknown_error)
            } catch (error: IOException) {
                saveError = StringValue.StringResource(R.string.network_error)
            } finally {
                isSaving = false
            }
        }
    }

    fun clearLogUpdatedMessage() {
        showLogUpdatedMessage = false
    }
}