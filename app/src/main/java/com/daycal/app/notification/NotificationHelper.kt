package com.daycal.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.daycal.app.MainActivity
import com.daycal.app.R
import com.daycal.app.data.AppSettings
import com.daycal.app.data.CountdownEvent
import com.daycal.app.data.CurrentWeather
import com.daycal.app.data.EventRepository
import com.daycal.app.util.BirthdayUtils
import com.daycal.app.util.CalendarUtils
import com.daycal.app.util.CountdownCalculator
import com.daycal.app.util.WeatherFormat
import java.time.LocalDate

/** 通知：到期提醒 + 常驻通知栏卡片。 */
object NotificationHelper {

    private const val CHANNEL_DUE = "daycal_due"
    private const val CHANNEL_ONGOING = "daycal_ongoing"
    private const val CHANNEL_BIRTHDAY = "daycal_birthday"
    private const val CHANNEL_WEATHER = "daycal_weather"
    private const val ID_ONGOING = 1001
    private const val ID_DUE_BASE = 2000
    private const val ID_BIRTHDAY = 3000
    private const val ID_WEATHER = 3001
    private const val MAX_ONGOING_LINES = 5

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DUE, "倒数日到期提醒", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "倒数日当天或提前几天提醒"
                enableVibration(true)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ONGOING, "倒数日常驻卡片", NotificationManager.IMPORTANCE_LOW).apply {
                description = "在通知栏持续显示倒数日与剩余天数，不发出声音"
                setSound(null, null)
                enableVibration(false)
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_BIRTHDAY, "生日祝福", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "生日当天发送一条祝福通知"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_WEATHER, "天气变化提醒", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "当日实况与上次相比变化较大时提醒"
            }
        )
    }

    fun canNotify(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    /** 数据变更、应用启动、周期任务都会调用。 */
    fun refreshAll(context: Context) {
        ensureChannels(context)
        if (!canNotify(context)) return
        updateOngoing(context)
        checkBirthday(context)
        if (AppSettings.get(context).current.dueNotification) checkDue(context)
    }

    /** 常驻通知：用 InboxStyle 一次列出多个倒数日及剩余天数。 */
    fun updateOngoing(context: Context) {
        val manager = NotificationManagerCompat.from(context)
        val settings = AppSettings.get(context)
        if (!settings.current.ongoingNotification || !canNotify(context)) {
            manager.cancel(ID_ONGOING)
            return
        }
        val now = System.currentTimeMillis()
        val events = EventRepository.get(context).load()
        val ordered = orderedEvents(events, now)
        val shown = ordered.take(MAX_ONGOING_LINES)

        val inbox = NotificationCompat.InboxStyle()
        if (shown.isEmpty()) {
            inbox.setBigContentTitle("倒数日历")
                .addLine("还没有倒数日，点开添加一个吧")
        } else {
            inbox.setBigContentTitle("倒数日历 · ${events.size} 个倒数日")
            shown.forEach { event ->
                val snapshot = CountdownCalculator.snapshot(event, now)
                inbox.addLine("${event.emoji} ${event.title}  ${countdownLabel(snapshot)}")
            }
            if (ordered.size > shown.size) {
                inbox.setSummaryText("还有 ${ordered.size - shown.size} 个倒数日")
            } else {
                inbox.setSummaryText("点击打开倒数日历")
            }
        }

        val first = shown.firstOrNull()
        val content = if (first == null) "查看全部倒数日"
        else "${first.emoji} ${first.title} · ${countdownLabel(CountdownCalculator.snapshot(first, now))}"

        val notification = NotificationCompat.Builder(context, CHANNEL_ONGOING)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("倒数日历 · ${events.size} 个倒数日")
            .setContentText(content)
            .setStyle(inbox)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openAppIntent(context))
            .build()
        manager.notify(ID_ONGOING, notification)
    }

    /** 生日当天发一条祝福，按年份去重，每年只发一次。 */
    private fun checkBirthday(context: Context) {
        val settings = AppSettings.get(context)
        val birthday = settings.current.birthday
        if (birthday.isEmpty() || !settings.current.birthdayNotification) return
        val today = LocalDate.now()
        if (!BirthdayUtils.isBirthdayToday(birthday, today)) return
        val key = "birthday_${today.year}"
        if (settings.wasNotified(key)) return

        val text = "今天是 ${BirthdayUtils.label(birthday)}，祝你生日快乐！愿新的一岁里，所有的期待都有回响。"
        val notification = NotificationCompat.Builder(context, CHANNEL_BIRTHDAY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🎂 生日快乐！")
            .setContentText("今天是你特别的日子，送你一份祝福")
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(ID_BIRTHDAY, notification)
        settings.markNotified(key)
    }

    /** 天气显著变化时通知：同一天同类变化只提醒一次，固定 ID 覆盖上一条避免堆积。 */
    fun notifyWeatherChange(
        context: Context,
        weather: CurrentWeather,
        changes: List<WeatherChange>
    ) {
        ensureChannels(context)
        if (changes.isEmpty() || !canNotify(context)) return
        val settings = AppSettings.get(context)
        if (!settings.current.weatherChangeNotification) return
        val typeKey = changes.map { it.type }.sorted().joinToString("_")
        val key = "weather_${LocalDate.now()}_$typeKey"
        if (settings.wasNotified(key)) return

        val text = changes.joinToString("；") { it.text }
        val notification = NotificationCompat.Builder(context, CHANNEL_WEATHER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${WeatherFormat.emoji(weather.weather)} 天气变化提醒 · ${weather.locationLabel}")
            .setContentText(changes.first().text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent(context))
            .build()
        NotificationManagerCompat.from(context).notify(ID_WEATHER, notification)
        settings.markNotified(key)
    }

    private fun checkDue(context: Context) {
        val settings = AppSettings.get(context)
        val advance = settings.current.advanceDays
        val today = LocalDate.now()
        val now = System.currentTimeMillis()
        EventRepository.get(context).load().forEach { event ->
            val snapshot = CountdownCalculator.snapshot(event, now)
            if (snapshot.isPast) return@forEach
            val days = snapshot.days
            val isToday = snapshot.isToday
            val shouldNotify = isToday || (advance > 0 && days <= advance.toLong())
            if (!shouldNotify) return@forEach

            val key = "${event.id}_${today}_${if (isToday) "today" else "d$days"}"
            if (settings.wasNotified(key)) return@forEach

            val title = if (isToday) "${event.emoji} ${event.title} 就是今天"
            else "${event.emoji} ${event.title} 还有 $days 天"
            val targetDate = CalendarUtils.toLocalDate(event.targetMillis)
            val text = "${CalendarUtils.formatFullDate(targetDate)} · ${CalendarUtils.weekdayCn(targetDate)}" +
                if (event.hasTime) " ${String.format(java.util.Locale.CHINA, "%02d:%02d", CalendarUtils.hourOf(event.targetMillis), CalendarUtils.minuteOf(event.targetMillis))}" else ""

            val notification = NotificationCompat.Builder(context, CHANNEL_DUE)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(openAppIntent(context))
                .build()
            NotificationManagerCompat.from(context).notify(
                ID_DUE_BASE + (event.id.hashCode() and 0x7fffffff) % 1000,
                notification
            )
            settings.markNotified(key)
        }
    }

    private fun countdownLabel(snapshot: com.daycal.app.util.CountdownSnapshot): String = when {
        snapshot.isToday -> "就是今天"
        snapshot.isPast -> "已过去 ${snapshot.days} 天"
        else -> "还有 ${snapshot.days} 天"
    }

    private fun orderedEvents(list: List<CountdownEvent>, now: Long): List<CountdownEvent> =
        list.sortedWith(
            compareBy<CountdownEvent> { CountdownCalculator.sortKey(it, now) < 0 }
                .thenBy { CountdownCalculator.sortKey(it, now) }
        )

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
