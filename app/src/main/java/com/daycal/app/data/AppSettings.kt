package com.daycal.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 应用设置的轻量持久化，供设置页、通知、主题与天气共用。 */
class AppSettings private constructor(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(read())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    val current: SettingsState get() = _state.value

    fun update(transform: (SettingsState) -> SettingsState) {
        val next = transform(_state.value)
        write(next)
        _state.value = next
    }

    /** 只在首次启动流程里调用：同意隐私政策与服务协议。 */
    fun acceptPrivacy() {
        prefs.edit().putBoolean(KEY_PRIVACY, true).apply()
        _state.value = _state.value.copy(privacyAccepted = true)
    }

    /** 保存生日（MM-DD），空串表示跳过。 */
    fun setBirthday(monthDay: String) {
        prefs.edit()
            .putString(KEY_BIRTHDAY, monthDay)
            .putBoolean(KEY_BIRTHDAY_SKIPPED, monthDay.isEmpty())
            .apply()
        _state.value = _state.value.copy(birthday = monthDay, birthdaySkipped = monthDay.isEmpty())
    }

    fun markNotified(key: String) {
        prefs.edit().putBoolean("$KEY_NOTIFIED_PREFIX$key", true).apply()
    }

    fun wasNotified(key: String): Boolean = prefs.getBoolean("$KEY_NOTIFIED_PREFIX$key", false)

    private fun write(next: SettingsState) {
        prefs.edit()
            .putBoolean(KEY_DUE, next.dueNotification)
            .putBoolean(KEY_ONGOING, next.ongoingNotification)
            .putInt(KEY_ADVANCE, next.advanceDays)
            .putInt(KEY_THEME, next.themeMode)
            .putBoolean(KEY_DYNAMIC, next.dynamicColor)
            .putString(KEY_CITY, next.weatherCity)
            .putBoolean(KEY_BIRTHDAY_NOTIFY, next.birthdayNotification)
            .putBoolean(KEY_WEATHER_CHANGE, next.weatherChangeNotification)
            .putInt(KEY_WEATHER_THRESHOLD, next.weatherChangeThreshold)
            .apply()
    }

    private fun read(): SettingsState = SettingsState(
        dueNotification = prefs.getBoolean(KEY_DUE, true),
        ongoingNotification = prefs.getBoolean(KEY_ONGOING, true),
        advanceDays = prefs.getInt(KEY_ADVANCE, 1),
        themeMode = prefs.getInt(KEY_THEME, 0),
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC, true),
        weatherCity = prefs.getString(KEY_CITY, "").orEmpty(),
        privacyAccepted = prefs.getBoolean(KEY_PRIVACY, false),
        birthday = prefs.getString(KEY_BIRTHDAY, "").orEmpty(),
        birthdaySkipped = prefs.getBoolean(KEY_BIRTHDAY_SKIPPED, false),
        birthdayNotification = prefs.getBoolean(KEY_BIRTHDAY_NOTIFY, true),
        weatherChangeNotification = prefs.getBoolean(KEY_WEATHER_CHANGE, true),
        weatherChangeThreshold = prefs.getInt(KEY_WEATHER_THRESHOLD, 5)
    )

    companion object {
        private const val PREFS_NAME = "daycal_settings"
        private const val KEY_DUE = "due_notification"
        private const val KEY_ONGOING = "ongoing_notification"
        private const val KEY_ADVANCE = "advance_days"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_DYNAMIC = "dynamic_color"
        private const val KEY_CITY = "weather_city"
        private const val KEY_PRIVACY = "privacy_accepted"
        private const val KEY_BIRTHDAY = "birthday"
        private const val KEY_BIRTHDAY_SKIPPED = "birthday_skipped"
        private const val KEY_BIRTHDAY_NOTIFY = "birthday_notification"
        private const val KEY_WEATHER_CHANGE = "weather_change_notification"
        private const val KEY_WEATHER_THRESHOLD = "weather_change_threshold"
        private const val KEY_NOTIFIED_PREFIX = "notified_"

        @Volatile
        private var instance: AppSettings? = null

        fun get(context: Context): AppSettings =
            instance ?: synchronized(this) {
                instance ?: AppSettings(context.applicationContext).also { instance = it }
            }
    }
}

data class SettingsState(
    val dueNotification: Boolean = true,
    val ongoingNotification: Boolean = true,
    /** 提前提醒天数：0 / 1 / 3 / 7。 */
    val advanceDays: Int = 1,
    /** 0 跟随系统、1 浅色、2 深色。 */
    val themeMode: Int = 0,
    val dynamicColor: Boolean = true,
    val weatherCity: String = "",
    /** 是否已同意隐私政策与服务协议；未同意时不允许进入应用。 */
    val privacyAccepted: Boolean = false,
    /** 生日，格式 MM-DD；不收集出生年份。 */
    val birthday: String = "",
    val birthdaySkipped: Boolean = false,
    val birthdayNotification: Boolean = true,
    val weatherChangeNotification: Boolean = true,
    /** 触发天气变化通知的温差阈值（摄氏度）：3 / 5 / 8。 */
    val weatherChangeThreshold: Int = 5
)
