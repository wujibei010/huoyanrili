package com.daycal.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.daycal.app.data.AppSettings
import com.daycal.app.data.CurrentWeather
import com.daycal.app.data.HistoryResult
import com.daycal.app.data.WeatherApi
import com.daycal.app.data.WeatherCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class WeatherUiState(
    val cityInput: String = "",
    val current: CurrentWeather? = null,
    val currentLoading: Boolean = false,
    val currentError: String? = null,
    val history: HistoryResult? = null,
    val historyLoading: Boolean = false,
    val historyError: String? = null,
    /** >0 表示快捷回看天数；0 表示自定义日期区间。 */
    val rangeDays: Int = 7,
    val customStart: LocalDate? = null,
    val customEnd: LocalDate? = null,
    val message: String? = null
)

class WeatherViewModel(private val appContext: Context) : ViewModel() {

    private val settings = AppSettings.get(appContext)

    private val _uiState = MutableStateFlow(
        WeatherUiState(cityInput = settings.current.weatherCity)
    )
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settings.state.collect { state ->
                if (state.weatherCity != _uiState.value.cityInput) {
                    _uiState.value = _uiState.value.copy(cityInput = state.weatherCity)
                    refreshAll()
                }
            }
        }
        refreshAll()
    }

    fun refreshAll() {
        loadCurrent()
        loadHistory()
    }

    /** 留空表示按客户端 IP 自动定位；6 位数字表示行政区划编码。 */
    fun setCity(input: String) {
        val city = input.trim()
        _uiState.value = _uiState.value.copy(cityInput = city, message = null)
        settings.update { it.copy(weatherCity = city) }
        refreshAll()
    }

    fun selectPreset(days: Int) {
        _uiState.value = _uiState.value.copy(rangeDays = days, message = null)
        loadHistory()
    }

    /** 自定义区间；返回校验后的错误文案，null 表示已接受并触发查询。 */
    fun setCustomRange(start: LocalDate, end: LocalDate): String? {
        val error = validateRange(start, end)
        if (error != null) return error
        _uiState.value = _uiState.value.copy(
            rangeDays = 0,
            customStart = start,
            customEnd = end,
            message = null
        )
        loadHistory()
        return null
    }

    fun consumeMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun loadCurrent() {
        val city = _uiState.value.cityInput
        _uiState.value = _uiState.value.copy(currentLoading = true, currentError = null)
        viewModelScope.launch {
            try {
                val raw = WeatherApi.currentRaw(city)
                WeatherCache.save(appContext, raw)
                val result = WeatherApi.parseCurrent(raw)
                _uiState.value = _uiState.value.copy(
                    current = result,
                    currentLoading = false,
                    currentError = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    currentLoading = false,
                    currentError = friendlyError(e)
                )
            }
        }
    }

    fun loadHistory() {
        val state = _uiState.value
        val (start, end) = dateRange(state)
        _uiState.value = state.copy(historyLoading = true, historyError = null)
        viewModelScope.launch {
            try {
                val result = WeatherApi.history(
                    state.cityInput,
                    start.format(DateTimeFormatter.ISO_LOCAL_DATE),
                    end.format(DateTimeFormatter.ISO_LOCAL_DATE)
                )
                _uiState.value = _uiState.value.copy(
                    history = result,
                    historyLoading = false,
                    historyError = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    historyLoading = false,
                    historyError = friendlyError(e)
                )
            }
        }
    }

    private fun dateRange(state: WeatherUiState): Pair<LocalDate, LocalDate> {
        val latest = latestHistoryDay()
        if (state.rangeDays > 0) {
            return latest.minusDays(state.rangeDays.toLong() - 1) to latest
        }
        return (state.customStart ?: latest.minusDays(6)) to (state.customEnd ?: latest)
    }

    private fun friendlyError(error: Throwable): String = when (error) {
        is WeatherApi.WeatherException -> error.message.orEmpty().ifBlank { "天气服务返回错误" }
        is SocketTimeoutException -> "请求超时，请稍后重试"
        is IOException -> "网络不可用，请检查网络连接"
        else -> error.message.orEmpty().ifBlank { "加载失败" }
    }

    companion object {
        const val MAX_HISTORY_DAYS = 366

        /** 历史天气最新可用日期：昨天（今天只有实况，没有历史日报）。 */
        fun latestHistoryDay(): LocalDate = LocalDate.now().minusDays(1)

        /** 历史天气最早可用日期：接口最多回看 366 天。 */
        fun earliestHistoryDay(): LocalDate = LocalDate.now().minusDays(MAX_HISTORY_DAYS.toLong())

        fun validateRange(start: LocalDate, end: LocalDate): String? {
            val latest = latestHistoryDay()
            val earliest = earliestHistoryDay()
            return when {
                start.isAfter(end) -> "开始日期不能晚于结束日期"
                end.isAfter(latest) -> "不支持未来天气，最晚只能查到昨天"
                start.isBefore(earliest) -> "最多只能回看 366 天"
                ChronoUnit.DAYS.between(start, end) + 1 > MAX_HISTORY_DAYS -> "查询区间不能超过 366 天"
                else -> null
            }
        }

        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    WeatherViewModel(context.applicationContext) as T
            }
    }
}
