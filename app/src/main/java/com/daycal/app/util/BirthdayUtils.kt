package com.daycal.app.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 生日只保存「月-日」，不收集出生年份。2 月 29 日在平年按 2 月 28 日处理。 */
object BirthdayUtils {

    fun parse(monthDay: String): Pair<Int, Int>? {
        val parts = monthDay.split("-")
        if (parts.size != 2) return null
        val month = parts[0].toIntOrNull() ?: return null
        val day = parts[1].toIntOrNull() ?: return null
        if (month !in 1..12 || day !in 1..31) return null
        return month to normalizedDay(month, day, 2024)
    }

    fun normalizedDay(month: Int, day: Int, year: Int): Int {
        if (month == 2 && day == 29 && !java.time.Year.isLeap(year.toLong())) return 28
        return day.coerceAtMost(LocalDate.of(year, month, 1).lengthOfMonth())
    }

    /** 今年（或平年归一化后）的生日日期。 */
    fun dateInYear(monthDay: String, year: Int): LocalDate? {
        val (month, day) = parse(monthDay) ?: return null
        return LocalDate.of(year, month, normalizedDay(month, day, year))
    }

    fun isBirthdayToday(monthDay: String, today: LocalDate = LocalDate.now()): Boolean =
        dateInYear(monthDay, today.year) == today

    /** 距离下一次生日的天数；0 表示就是今天。 */
    fun daysUntilNext(monthDay: String, today: LocalDate = LocalDate.now()): Long? {
        val thisYear = dateInYear(monthDay, today.year) ?: return null
        val next = if (thisYear.isBefore(today)) dateInYear(monthDay, today.year + 1) ?: return null
        else thisYear
        return ChronoUnit.DAYS.between(today, next)
    }

    fun label(monthDay: String): String {
        val (month, day) = parse(monthDay) ?: return "未设置"
        return "${month}月${day}日"
    }
}
