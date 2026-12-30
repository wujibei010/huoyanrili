package com.daycal.app.data

import android.content.Context

/** 当日实况缓存：天气页请求成功后写入，桌面天气小组件读取，避免小组件内做网络请求。 */
object WeatherCache {
    private const val PREFS = "daycal_weather_cache"
    private const val KEY_RAW = "raw"
    private const val KEY_TIME = "time"
    private const val MAX_AGE_MS = 2 * 60 * 60 * 1000L

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(context: Context, raw: String) {
        prefs(context).edit()
            .putString(KEY_RAW, raw)
            .putLong(KEY_TIME, System.currentTimeMillis())
            .apply()
    }

    fun read(context: Context): CurrentWeather? = runCatching {
        val raw = prefs(context).getString(KEY_RAW, null) ?: return null
        WeatherApi.parseCurrent(raw)
    }.getOrNull()

    fun reportTime(context: Context): String =
        read(context)?.reportTime.orEmpty()

    fun isStale(context: Context): Boolean {
        val p = prefs(context)
        val raw = p.getString(KEY_RAW, null)
        val time = p.getLong(KEY_TIME, 0L)
        return raw.isNullOrBlank() || System.currentTimeMillis() - time > MAX_AGE_MS
    }
}
