package com.daycal.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * uapis.cn 天气接口客户端。
 *
 * 只使用「当日实况」与「历史天气」两个能力：
 *  - GET /api/v1/misc/weather?extended=true
 *  - GET /api/v1/misc/weather/history?start_date=&end_date=
 * 不请求 forecast / hourly / minutely 等任何未来预报数据。
 */
object WeatherApi {

    private const val BASE = "https://uapis.cn/api/v1/misc/weather"
    private const val HISTORY = "$BASE/history"
    private const val CONNECT_TIMEOUT = 10_000
    private const val READ_TIMEOUT = 15_000

    class WeatherException(message: String) : Exception(message)

    /**
     * 返回当日实况原始 JSON 字符串，便于调用方缓存给小组件使用。
     * cityInput 为空时按客户端 IP 自动定位；纯 6 位数字按 adcode 查询，其余按城市名查询。
     */
    suspend fun currentRaw(cityInput: String): String = withContext(Dispatchers.IO) {
        val params = locationParams(cityInput) + ("extended" to "true")
        get(BASE, params).toString()
    }

    /** 从缓存或原始 JSON 解析当日实况。 */
    fun parseCurrent(raw: String): CurrentWeather {
        val obj = JSONObject(raw)
        val air = obj.optJSONObject("air_pollutants")
        return CurrentWeather(
            province = obj.optString("province"),
            city = obj.optString("city"),
            district = obj.optString("district"),
            adcode = obj.optString("adcode"),
            weather = obj.optString("weather"),
            temperature = obj.doubleOrNull("temperature"),
            windDirection = obj.optString("wind_direction"),
            windPower = obj.optString("wind_power"),
            humidity = obj.intOrNull("humidity"),
            reportTime = obj.optString("report_time"),
            feelsLike = obj.doubleOrNull("feels_like"),
            visibility = obj.doubleOrNull("visibility"),
            pressure = obj.doubleOrNull("pressure"),
            uv = obj.intOrNull("uv"),
            aqi = obj.intOrNull("aqi"),
            aqiCategory = obj.optString("aqi_category"),
            aqiPrimary = obj.optString("aqi_primary"),
            pm25 = air?.intOrNull("pm25"),
            pm10 = air?.intOrNull("pm10"),
            precipitation = obj.doubleOrNull("precipitation"),
            cloud = obj.intOrNull("cloud")
        )
    }

    /** 查询 [startDate, endDate] 区间的每日历史天气，日期格式 yyyy-MM-dd。 */
    suspend fun history(cityInput: String, startDate: String, endDate: String): HistoryResult =
        withContext(Dispatchers.IO) {
            val params = locationParams(cityInput) +
                ("start_date" to startDate) +
                ("end_date" to endDate)
            val obj = get(HISTORY, params)
            val summaryObj = obj.optJSONObject("summary") ?: JSONObject()
            val summary = HistorySummary(
                startDate = summaryObj.optString("start_date", startDate),
                endDate = summaryObj.optString("end_date", endDate),
                days = summaryObj.optInt("days"),
                rainyDays = summaryObj.optInt("rainy_days"),
                precipitationDays = summaryObj.optInt("precipitation_days"),
                totalRain = summaryObj.doubleOrNull("total_rain"),
                totalPrecipitation = summaryObj.doubleOrNull("total_precipitation"),
                maxDailyRain = summaryObj.doubleOrNull("max_daily_rain"),
                maxDailyRainDate = summaryObj.optString("max_daily_rain_date")
            )
            val dailyArray = obj.optJSONArray("daily")
            val daily = if (dailyArray == null) emptyList() else
                (0 until dailyArray.length()).mapNotNull { i ->
                    val d = dailyArray.optJSONObject(i) ?: return@mapNotNull null
                    val date = d.optString("date")
                    if (date.isBlank()) return@mapNotNull null
                    HistoryDay(
                        date = date,
                        weather = d.optString("weather"),
                        tempMax = d.doubleOrNull("temp_max"),
                        tempMin = d.doubleOrNull("temp_min"),
                        precipitation = d.doubleOrNull("precipitation"),
                        rain = d.doubleOrNull("rain"),
                        snowfall = d.doubleOrNull("snowfall"),
                        precipitationHours = d.intOrNull("precipitation_hours"),
                        rained = d.optBoolean("rained", false)
                    )
                }
            HistoryResult(
                latitude = obj.doubleOrNull("latitude"),
                longitude = obj.doubleOrNull("longitude"),
                timezone = obj.optString("timezone"),
                summary = summary,
                daily = daily
            )
        }

    private fun locationParams(cityInput: String): List<Pair<String, String>> {
        val raw = cityInput.trim()
        if (raw.isEmpty()) return emptyList()
        return if (raw.length == 6 && raw.all { it.isDigit() }) listOf("adcode" to raw)
        else listOf("city" to raw)
    }

    private fun get(endpoint: String, params: List<Pair<String, String>>): JSONObject {
        val query = params.joinToString("&") { (key, value) ->
            "$key=${URLEncoder.encode(value, "UTF-8")}"
        }
        val url = URL(if (query.isEmpty()) endpoint else "$endpoint?$query")
        var connection: HttpURLConnection? = null
        try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT
                readTimeout = READ_TIMEOUT
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "DayCal/1.0")
            }
            val code = connection.responseCode
            val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw WeatherException(readErrorMessage(body).ifBlank { "请求失败（HTTP $code）" })
            }
            val obj = JSONObject(body)
            if (obj.has("error")) {
                throw WeatherException(obj.optString("details").ifBlank { obj.optString("error") })
            }
            return obj
        } finally {
            connection?.disconnect()
        }
    }

    private fun readErrorMessage(body: String): String = runCatching {
        val obj = JSONObject(body)
        obj.optString("details").ifBlank { obj.optString("error") }
    }.getOrDefault("")

    private fun JSONObject.doubleOrNull(key: String): Double? =
        if (has(key) && !isNull(key)) optDouble(key).takeIf { !it.isNaN() && !it.isInfinite() }
        else null

    private fun JSONObject.intOrNull(key: String): Int? =
        if (has(key) && !isNull(key)) optInt(key) else null
}
