package com.daycal.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object CalendarUtils {

    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val fullDateFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("M月d日", Locale.CHINA)
    private val weekdays = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

    fun today(): LocalDate = LocalDate.now()

    fun startOfDayMillis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun millisOf(date: LocalDate, hour: Int, minute: Int): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    fun toLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun hourOf(millis: Long): Int =
        Instant.ofEpochMilli(millis).atZone(zone).hour

    fun minuteOf(millis: Long): Int =
        Instant.ofEpochMilli(millis).atZone(zone).minute

    /** 日历天数差：今天 -> 目标日期。正数表示还有多少天，负数表示已过去多少天。 */
    fun calendarDaysUntil(target: LocalDate): Long =
        ChronoUnit.DAYS.between(today(), target)

    fun formatFullDate(date: LocalDate): String = date.format(fullDateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun weekdayCn(date: LocalDate): String = weekdays[date.dayOfWeek.value - 1]

    /** 以周一为首列生成 6 行 7 列的月历格子。 */
    fun monthGrid(month: YearMonth): List<LocalDate> {
        val first = month.atDay(1)
        val start = first.minusDays((first.dayOfWeek.value - 1).toLong())
        return List(42) { index -> start.plusDays(index.toLong()) }
    }

    fun yearProgress(date: LocalDate = today()): Float {
        val length = date.lengthOfYear().toFloat()
        return (date.dayOfYear.toFloat() / length).coerceIn(0f, 1f)
    }

    fun weekProgress(date: LocalDate = today()): Float =
        (date.dayOfWeek.value.toFloat() / 7f).coerceIn(0f, 1f)

    fun daysLeftInYear(date: LocalDate = today()): Int =
        date.lengthOfYear() - date.dayOfYear

    fun daysLeftInWeek(date: LocalDate = today()): Int =
        7 - date.dayOfWeek.value
}
