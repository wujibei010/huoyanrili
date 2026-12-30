package com.daycal.app.util

import com.daycal.app.data.CountdownEvent
import kotlin.math.abs

private const val DAY_MS = 24L * 60L * 60L * 1000L
private const val HOUR_MS = 60L * 60L * 1000L
private const val MINUTE_MS = 60L * 1000L

/** 一次倒计时的快照，供 UI 与小组件共用。 */
data class CountdownSnapshot(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isPast: Boolean,
    val isToday: Boolean,
    val progress: Float
)

object CountdownCalculator {

    fun snapshot(event: CountdownEvent, nowMillis: Long = System.currentTimeMillis()): CountdownSnapshot {
        val progress = progressOf(event, nowMillis)
        return if (event.hasTime) {
            val diff = event.targetMillis - nowMillis
            val past = diff < 0
            val value = abs(diff)
            CountdownSnapshot(
                days = value / DAY_MS,
                hours = (value % DAY_MS) / HOUR_MS,
                minutes = (value % HOUR_MS) / MINUTE_MS,
                seconds = (value % MINUTE_MS) / 1000L,
                isPast = past,
                isToday = !past && diff < DAY_MS,
                progress = progress
            )
        } else {
            val days = CalendarUtils.calendarDaysUntil(CalendarUtils.toLocalDate(event.targetMillis))
            CountdownSnapshot(
                days = abs(days),
                hours = 0,
                minutes = 0,
                seconds = 0,
                isPast = days < 0,
                isToday = days == 0L,
                progress = progress
            )
        }
    }

    /** 距离下一个事件的排序值，越小越靠前（仅用于筛选未过期的事件）。 */
    fun sortKey(event: CountdownEvent, nowMillis: Long): Long =
        if (event.hasTime) event.targetMillis - nowMillis
        else CalendarUtils.calendarDaysUntil(CalendarUtils.toLocalDate(event.targetMillis))

    private fun progressOf(event: CountdownEvent, nowMillis: Long): Float {
        val span = event.targetMillis - event.createdAt
        if (span <= 0L) return 1f
        return ((nowMillis - event.createdAt).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
}
