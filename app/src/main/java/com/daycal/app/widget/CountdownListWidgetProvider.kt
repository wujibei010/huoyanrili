package com.daycal.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.daycal.app.MainActivity
import com.daycal.app.R
import com.daycal.app.data.CountdownEvent
import com.daycal.app.data.EventRepository
import com.daycal.app.util.CountdownCalculator

/** 桌面小组件：一次显示多个倒数日与剩余天数。 */
class CountdownListWidgetProvider : BaseWidgetProvider() {

    override val providerClass: Class<out AppWidgetProvider> = CountdownListWidgetProvider::class.java

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        private const val MAX_ROWS = 4

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_list)
            val now = System.currentTimeMillis()
            val events = EventRepository.get(context).load()
            val ordered = orderedEvents(events, now)

            views.setTextViewText(
                R.id.widget_list_title,
                "倒数日历 · ${events.size} 个倒数日"
            )
            views.removeAllViews(R.id.widget_list_container)

            if (ordered.isEmpty()) {
                val row = RemoteViews(context.packageName, R.layout.widget_list_row)
                row.setTextViewText(R.id.row_emoji, "✨")
                row.setTextViewText(R.id.row_title, "还没有倒数日")
                row.setTextViewText(R.id.row_days, "去添加")
                views.addView(R.id.widget_list_container, row)
            } else {
                ordered.take(MAX_ROWS).forEach { event ->
                    val row = RemoteViews(context.packageName, R.layout.widget_list_row)
                    val snapshot = CountdownCalculator.snapshot(event, now)
                    row.setTextViewText(R.id.row_emoji, event.emoji)
                    row.setTextViewText(R.id.row_title, event.title)
                    row.setTextViewText(
                        R.id.row_days,
                        when {
                            snapshot.isToday -> "就是今天"
                            snapshot.isPast -> "已过去 ${snapshot.days} 天"
                            else -> "${snapshot.days} 天"
                        }
                    )
                    views.addView(R.id.widget_list_container, row)
                }
            }
            views.setTextViewText(
                R.id.widget_list_hint,
                if (ordered.size > MAX_ROWS) "还有 ${ordered.size - MAX_ROWS} 个 · 点击查看全部"
                else context.getString(R.string.widget_tap_hint)
            )

            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                ?: Intent(context, MainActivity::class.java)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(
                    context, widgetId, launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            manager.updateAppWidget(widgetId, views)
        }

        private fun orderedEvents(list: List<CountdownEvent>, now: Long): List<CountdownEvent> =
            list.sortedWith(
                compareBy<CountdownEvent> { CountdownCalculator.sortKey(it, now) < 0 }
                    .thenBy { CountdownCalculator.sortKey(it, now) }
            )
    }
}
