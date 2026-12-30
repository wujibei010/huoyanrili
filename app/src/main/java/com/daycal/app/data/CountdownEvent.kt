package com.daycal.app.data

/**
 * 一个倒数日事件。
 * targetMillis 为本地时区下的目标时刻（无时间时为当天 00:00）。
 */
data class CountdownEvent(
    val id: String,
    val title: String,
    val targetMillis: Long,
    val hasTime: Boolean = false,
    val emoji: String = "🎯",
    val colorIndex: Int = 0,
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
