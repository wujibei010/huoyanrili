package com.daycal.app.data

/** 当日实况天气，对应 /api/v1/misc/weather?extended=true。 */
data class CurrentWeather(
    val province: String,
    val city: String,
    val district: String,
    val adcode: String,
    val weather: String,
    val temperature: Double?,
    val windDirection: String,
    val windPower: String,
    val humidity: Int?,
    val reportTime: String,
    val feelsLike: Double?,
    val visibility: Double?,
    val pressure: Double?,
    val uv: Int?,
    val aqi: Int?,
    val aqiCategory: String,
    val aqiPrimary: String,
    val pm25: Int?,
    val pm10: Int?,
    val precipitation: Double?,
    val cloud: Int?
) {
    val locationLabel: String
        get() = listOf(province, city, district)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" · ")
            .ifBlank { "自动定位" }
}

/** 历史天气中的单日记录。 */
data class HistoryDay(
    val date: String,
    val weather: String,
    val tempMax: Double?,
    val tempMin: Double?,
    val precipitation: Double?,
    val rain: Double?,
    val snowfall: Double?,
    val precipitationHours: Int?,
    val rained: Boolean
)

/** 历史天气区间汇总。 */
data class HistorySummary(
    val startDate: String,
    val endDate: String,
    val days: Int,
    val rainyDays: Int,
    val precipitationDays: Int,
    val totalRain: Double?,
    val totalPrecipitation: Double?,
    val maxDailyRain: Double?,
    val maxDailyRainDate: String
)

/** 历史天气完整结果。 */
data class HistoryResult(
    val latitude: Double?,
    val longitude: Double?,
    val timezone: String,
    val summary: HistorySummary,
    val daily: List<HistoryDay>
)
