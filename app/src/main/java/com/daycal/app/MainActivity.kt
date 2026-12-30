package com.daycal.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daycal.app.data.AppSettings
import com.daycal.app.data.EventRepository
import com.daycal.app.data.FestivalCategory
import com.daycal.app.notification.NotificationHelper
import com.daycal.app.notification.NotificationScheduler
import com.daycal.app.ui.FestivalScreen
import com.daycal.app.ui.HomeScreen
import com.daycal.app.ui.MainViewModel
import com.daycal.app.ui.OnboardingGate
import com.daycal.app.ui.SettingsScreen
import com.daycal.app.ui.SolarTermScreen
import com.daycal.app.ui.WeatherScreen
import com.daycal.app.ui.WeatherViewModel
import com.daycal.app.ui.theme.DayCalTheme
import com.daycal.app.widget.BirthdayWidgetProvider
import com.daycal.app.widget.FestivalWidgetProvider
import com.daycal.app.widget.WeatherWidgetProvider
import com.daycal.app.widget.WidgetRefresher

private enum class AppTab { COUNTDOWN, FESTIVAL, SOLAR_TERM, WEATHER, SETTINGS }

class MainActivity : ComponentActivity() {
    private var lastWeatherRefresh = 0L
    private var frequentRefreshCount = 0

    private fun guardedWeatherRefresh(action: () -> Unit) {
        val now = android.os.SystemClock.elapsedRealtime()
        if (lastWeatherRefresh != 0L && now - lastWeatherRefresh < 5_000L) {
            frequentRefreshCount++
            if (frequentRefreshCount >= 5) {
                android.widget.Toast.makeText(this, "频繁操作，应用即将退出", android.widget.Toast.LENGTH_LONG).show()
                finishAffinity()
            } else {
                android.widget.Toast.makeText(this, "勿频繁操作，请稍后再试", android.widget.Toast.LENGTH_SHORT).show()
            }
            return
        }
        lastWeatherRefresh = now
        frequentRefreshCount = 0
        action()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settings = AppSettings.get(this)
        NotificationScheduler.schedule(this)
        WidgetRefresher.refresh(this)
        val startTab = when {
            intent.getBooleanExtra(WeatherWidgetProvider.EXTRA_OPEN_WEATHER, false) -> AppTab.WEATHER
            intent.getBooleanExtra(FestivalWidgetProvider.EXTRA_OPEN_FESTIVAL, false) -> AppTab.FESTIVAL
            intent.getBooleanExtra(BirthdayWidgetProvider.EXTRA_OPEN_SETTINGS, false) -> AppTab.SETTINGS
            else -> AppTab.COUNTDOWN
        }

        setContent {
            val settingsState by settings.state.collectAsState()
            val systemDark = isSystemInDarkTheme()
            DayCalTheme(
                darkTheme = when (settingsState.themeMode) {
                    1 -> false
                    2 -> true
                    else -> systemDark
                },
                dynamicColor = settingsState.dynamicColor
            ) {
                OnboardingGate(settings = settings, onExit = { finishAffinity() }) {
                    var tab by remember { mutableStateOf(startTab) }
                    val permissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { WidgetRefresher.refresh(this@MainActivity) }

                    LaunchedEffect(Unit) {
                        if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(this@MainActivity)) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    BackHandler(enabled = tab != AppTab.COUNTDOWN) { tab = AppTab.COUNTDOWN }

                    val repository = EventRepository.get(this)
                    val homeViewModel: MainViewModel = viewModel(factory = MainViewModel.factory(repository))
                    val weatherViewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.factory(this))

                    val tabs: List<Triple<AppTab, String, ImageVector>> = listOf(
                        Triple(AppTab.COUNTDOWN, "倒数日", Icons.Default.DateRange),
                        Triple(AppTab.FESTIVAL, "节日", Icons.Default.Celebration),
                        Triple(AppTab.SOLAR_TERM, "节气", Icons.Default.Eco),
                        Triple(AppTab.WEATHER, "天气", Icons.Default.Cloud),
                        Triple(AppTab.SETTINGS, "设置", Icons.Default.Settings)
                    )

                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f)) {
                            when (tab) {
                                AppTab.COUNTDOWN -> HomeScreen(
                                    viewModel = homeViewModel,
                                    onEventsChanged = { WidgetRefresher.refresh(this@MainActivity) },
                                    onOpenWeather = { tab = AppTab.WEATHER },
                                    onWeatherRetry = { action -> guardedWeatherRefresh(action) }
                                )
                                AppTab.FESTIVAL -> FestivalScreen(
                                    onAddToCountdown = { festival, date ->
                                        val color = when (festival.category) {
                                            FestivalCategory.TRADITIONAL -> 1
                                            FestivalCategory.STATUTORY -> 0
                                            FestivalCategory.INTERNATIONAL -> 3
                                        }
                                        homeViewModel.addEvent(
                                            festival.name, date, 0, 0, false, festival.emoji, color
                                        )
                                        homeViewModel.selectDate(date)
                                        WidgetRefresher.refresh(this@MainActivity)
                                    }
                                )
                                AppTab.SOLAR_TERM -> SolarTermScreen(onAddToCountdown = { term, date ->
                                    homeViewModel.addEvent(term.name, date, 0, 0, false, term.emoji, 1)
                                    homeViewModel.selectDate(date)
                                    WidgetRefresher.refresh(this@MainActivity)
                                    android.widget.Toast.makeText(this@MainActivity, "已添加 ${term.name} 到倒数日（日期为近似值）", android.widget.Toast.LENGTH_LONG).show()
                                })
                                AppTab.WEATHER -> WeatherScreen(
                                    viewModel = weatherViewModel,
                                    onBack = { tab = AppTab.COUNTDOWN },
                                    onRefreshAction = { action -> guardedWeatherRefresh(action) }
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    onChanged = { WidgetRefresher.refresh(this@MainActivity) }
                                )
                            }
                        }
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            tabs.forEach { (item, label, icon) ->
                                NavigationBarItem(
                                    selected = tab == item,
                                    onClick = { tab = item },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        WidgetRefresher.refresh(this)
    }
}
