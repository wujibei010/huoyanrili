package com.daycal.app.data

import android.content.Context
import com.daycal.app.util.CalendarUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/**
 * 轻量持久化：SharedPreferences + JSON。数据量很小，无需引入数据库。
 * 对外暴露 StateFlow，UI 与小组件均读取同一份数据。
 */
class EventRepository private constructor(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _events = MutableStateFlow(readEvents())
    val events: StateFlow<List<CountdownEvent>> = _events.asStateFlow()

    init {
        ensureSeed()
    }

    fun load(): List<CountdownEvent> = _events.value

    fun add(event: CountdownEvent) {
        writeEvents(_events.value + event)
    }

    fun update(event: CountdownEvent) {
        writeEvents(_events.value.map { if (it.id == event.id) event else it })
    }

    fun remove(id: String) {
        writeEvents(_events.value.filterNot { it.id == id })
    }

    fun setPinned(id: String, pinned: Boolean) {
        writeEvents(_events.value.map { if (it.id == id) it.copy(pinned = pinned) else it })
    }

    /** 首页主卡片与桌面小组件共用的「主角事件」挑选规则。 */
    fun pickHero(nowMillis: Long = System.currentTimeMillis()): CountdownEvent? {
        val list = _events.value
        if (list.isEmpty()) return null
        list.filter { it.pinned }
            .sortedBy { it.targetMillis }
            .firstOrNull()
            ?.let { return it }
        return list.sortedBy { it.targetMillis }
            .firstOrNull { it.targetMillis >= nowMillis }
            ?: list.maxByOrNull { it.targetMillis }
    }

    private fun ensureSeed() {
        if (prefs.getBoolean(KEY_SEEDED, false)) return
        val today = LocalDate.now()
        val newYear = LocalDate.of(today.year + 1, 1, 1)
        val sample = listOf(
            CountdownEvent(
                id = UUID.randomUUID().toString(),
                title = "新年",
                targetMillis = CalendarUtils.startOfDayMillis(newYear),
                emoji = "🎉",
                colorIndex = 1,
                pinned = true
            ),
            CountdownEvent(
                id = UUID.randomUUID().toString(),
                title = "我的第一个倒数日",
                targetMillis = CalendarUtils.startOfDayMillis(today.plusDays(30)),
                emoji = "🌟",
                colorIndex = 0
            )
        )
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
        writeEvents(sample)
    }

    private fun writeEvents(list: List<CountdownEvent>) {
        val array = JSONArray()
        list.forEach { event ->
            array.put(JSONObject().apply {
                put(KEY_ID, event.id)
                put(KEY_TITLE, event.title)
                put(KEY_TARGET, event.targetMillis)
                put(KEY_HAS_TIME, event.hasTime)
                put(KEY_EMOJI, event.emoji)
                put(KEY_COLOR, event.colorIndex)
                put(KEY_PINNED, event.pinned)
                put(KEY_CREATED, event.createdAt)
            })
        }
        prefs.edit().putString(KEY_EVENTS, array.toString()).apply()
        _events.value = list
    }

    private fun readEvents(): List<CountdownEvent> {
        val raw = prefs.getString(KEY_EVENTS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                runCatching {
                    val obj = array.getJSONObject(index)
                    CountdownEvent(
                        id = obj.getString(KEY_ID),
                        title = obj.getString(KEY_TITLE),
                        targetMillis = obj.getLong(KEY_TARGET),
                        hasTime = obj.optBoolean(KEY_HAS_TIME, false),
                        emoji = obj.optString(KEY_EMOJI, "🎯"),
                        colorIndex = obj.optInt(KEY_COLOR, 0),
                        pinned = obj.optBoolean(KEY_PINNED, false),
                        createdAt = obj.optLong(KEY_CREATED, System.currentTimeMillis())
                    )
                }.getOrNull()
            }
        } catch (ignored: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "daycal_events"
        private const val KEY_EVENTS = "events_json"
        private const val KEY_SEEDED = "seeded"
        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_TARGET = "target"
        private const val KEY_HAS_TIME = "hasTime"
        private const val KEY_EMOJI = "emoji"
        private const val KEY_COLOR = "color"
        private const val KEY_PINNED = "pinned"
        private const val KEY_CREATED = "created"

        @Volatile
        private var instance: EventRepository? = null

        fun get(context: Context): EventRepository =
            instance ?: synchronized(this) {
                instance ?: EventRepository(context.applicationContext).also { instance = it }
            }
    }
}
