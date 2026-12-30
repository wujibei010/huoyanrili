package com.daycal.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.daycal.app.data.AppSettings
import com.daycal.app.data.CurrentWeather
import com.daycal.app.data.HistoryDay
import com.daycal.app.data.WeatherApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

enum class DayWeatherKind { TODAY, HISTORY, FUTURE, OUT_OF_RANGE }

data class SelectedDayWeatherState(
    val date: LocalDate = LocalDate.now(),
    val kind: DayWeatherKind = DayWeatherKind.TODAY,
    val loading: Boolean = false,
    val current: CurrentWeather? = null,
    val day: HistoryDay? = null,
    val error: String? = null,
    val hint: String? = null
) {
    val kindLabel: String
        get() = when (kind) {
            DayWeatherKind.TODAY -> "今日实况"
            DayWeatherKind.HISTORY -> "历史天气"
            DayWeatherKind.FUTURE -> "未来日期"
            DayWeatherKind.OUT_OF_RANGE -> "超出可查范围"
        }
}

/** 首页日历选中某一天后，按需查询那一天的天气；仍然只查今日实况与历史，不查未来。 */
class SelectedDayWeatherViewModel(private val appContext: Context) : ViewModel() {

    private val settings = AppSettings.get(appContext)
    private val _state = MutableStateFlow(SelectedDayWeatherState())
    val state: StateFlow<SelectedDayWeatherState> = _state.asStateFlow()
    private var loadJob: Job? = null

    fun load(date: LocalDate) {
        loadJob?.cancel()
        val today = LocalDate.now()
        val kind = when {
            date.isAfter(today) -> DayWeatherKind.FUTURE
            date == today -> DayWeatherKind.TODAY
            date.isBefore(WeatherViewModel.earliestHistoryDay()) -> DayWeatherKind.OUT_OF_RANGE
            else -> DayWeatherKind.HISTORY
        }
        val hint = when (kind) {
            DayWeatherKind.FUTURE -> "不支持未来天气：只能查看今日实况与过去 366 天的历史天气"
            DayWeatherKind.OUT_OF_RANGE -> "最多只能回看 366 天，这一天没有可用的历史天气"
            else -> null
        }
        _state.value = SelectedDayWeatherState(
            date = date,
            kind = kind,
            loading = kind == DayWeatherKind.TODAY || kind == DayWeatherKind.HISTORY,
            hint = hint
        )
        if (kind != DayWeatherKind.TODAY && kind != DayWeatherKind.HISTORY) return

        loadJob = viewModelScope.launch {
            try {
                val city = settings.current.weatherCity
                if (kind == DayWeatherKind.TODAY) {
                    val raw = WeatherApi.currentRaw(city)
                    _state.value = _state.value.copy(
                        loading = false,
                        current = WeatherApi.parseCurrent(raw),
                        error = null
                    )
                } else {
                    val iso = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val result = WeatherApi.history(city, iso, iso)
                    val day = result.daily.firstOrNull { it.date == iso } ?: result.daily.firstOrNull()
                    _state.value = _state.value.copy(
                        loading = false,
                        day = day,
                        hint = if (day == null) "这一天暂时没有历史天气数据" else null,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = friendlyError(e))
            }
        }
    }

    private fun friendlyError(error: Throwable): String = when (error) {
        is WeatherApi.WeatherException -> error.message.orEmpty().ifBlank { "天气服务返回错误" }
        is SocketTimeoutException -> "请求超时，点重试再试一次"
        is IOException -> "网络不可用，请检查网络连接"
        else -> error.message.orEmpty().ifBlank { "加载失败" }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SelectedDayWeatherViewModel(context.applicationContext) as T
            }
    }
}
