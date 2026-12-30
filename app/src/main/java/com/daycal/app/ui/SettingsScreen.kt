package com.daycal.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.daycal.app.data.AppSettings
import com.daycal.app.data.FestivalData
import com.daycal.app.data.SettingsState
import com.daycal.app.notification.NotificationHelper
import com.daycal.app.util.BirthdayUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by settings.state.collectAsState()
    val context = LocalContext.current
    var permissionVersion by remember { mutableStateOf(0) }
    var cityText by remember(state.weatherCity) { mutableStateOf(state.weatherCity) }
    var showBirthdayPicker by remember { mutableStateOf(false) }
    var showPermissions by remember { mutableStateOf(false) }
    var showPolicy by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        permissionVersion++
        onChanged()
    }
    val granted = remember(permissionVersion) { NotificationHelper.canNotify(context) }

    fun update(transform: (SettingsState) -> SettingsState) {
        settings.update(transform)
        onChanged()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("设置", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "通知、外观与天气偏好",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!granted && Build.VERSION.SDK_INT >= 33) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "通知权限未开启",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "开启后才能显示到期提醒和常驻通知",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text("授予通知权限")
                            }
                        }
                    }
                }
            }

            item {
                SettingsGroup("通知") {
                    SettingsSwitchRow(
                        "到期提醒",
                        "倒数日当天或提前几天推送通知",
                        state.dueNotification
                    ) { value -> update { it.copy(dueNotification = value) } }
                    SettingsSwitchRow(
                        "常驻通知卡片",
                        "在通知栏持续显示多个倒数日与剩余天数",
                        state.ongoingNotification
                    ) { value -> update { it.copy(ongoingNotification = value) } }
                    Spacer(Modifier.height(8.dp))
                    Text("提前提醒", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "当天", 1 to "1 天", 3 to "3 天", 7 to "7 天").forEach { (days, label) ->
                            FilterChip(
                                selected = state.advanceDays == days,
                                onClick = { update { it.copy(advanceDays = days) } },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                SettingsGroup("生日") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (state.birthday.isEmpty()) "未设置生日" else "我的生日 · ${BirthdayUtils.label(state.birthday)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "只记录月日，不收集出生年份",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { showBirthdayPicker = true }) { Text("修改") }
                    }
                    Spacer(Modifier.height(8.dp))
                    SettingsSwitchRow(
                        "生日祝福通知",
                        "生日当天发送一条祝福",
                        state.birthdayNotification
                    ) { value -> update { it.copy(birthdayNotification = value) } }
                }
            }

            item {
                SettingsGroup("外观") {
                    Text("主题", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "跟随系统", 1 to "浅色", 2 to "深色").forEach { (mode, label) ->
                            FilterChip(
                                selected = state.themeMode == mode,
                                onClick = { update { it.copy(themeMode = mode) } },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SettingsSwitchRow(
                        "动态取色",
                        "Android 12+ 使用壁纸配色",
                        state.dynamicColor
                    ) { value -> update { it.copy(dynamicColor = value) } }
                }
            }

            item {
                SettingsGroup("天气") {
                    Text(
                        "默认城市，留空按 IP 自动定位；也可填 6 位行政区划编码",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = cityText,
                            onValueChange = { cityText = it },
                            label = { Text("城市 / adcode") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { update { it.copy(weatherCity = cityText.trim()) } }) {
                            Text("保存")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SettingsSwitchRow(
                        "天气变化提醒",
                        "每 3 小时自动请求实况，变化较大时通知",
                        state.weatherChangeNotification
                    ) { value -> update { it.copy(weatherChangeNotification = value) } }
                    Spacer(Modifier.height(8.dp))
                    Text("温差阈值", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "天气现象、空气质量等级、降雨状态变化也会提醒",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3 to "3°", 5 to "5°", 8 to "8°").forEach { (value, label) ->
                            FilterChip(
                                selected = state.weatherChangeThreshold == value,
                                onClick = { update { it.copy(weatherChangeThreshold = value) } },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                SettingsGroup("关于") {
                    AboutRow("版本", "1.0")
                    AboutRow("内置节日", "${FestivalData.all.size} 个")
                    AboutRow("天气数据", "uapis.cn 实况与历史天气")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "天气仅支持今日实况与过去 366 天历史，不提供未来预报。节日为内置只读数据，与自建倒数日相互独立。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { showPermissions = true }, modifier = Modifier.weight(1f)) {
                            Text("权限使用说明")
                        }
                        TextButton(onClick = { showPolicy = true }, modifier = Modifier.weight(1f)) {
                            Text("隐私政策与服务协议")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(48.dp)) }
        }
    }

    if (showBirthdayPicker) {
        BirthdayPickerDialog(
            onConfirm = {
                settings.setBirthday(it)
                onChanged()
                showBirthdayPicker = false
            },
            onDismiss = { showBirthdayPicker = false }
        )
    }
    if (showPermissions) PermissionInfoDialog(onDismiss = { showPermissions = false })
    if (showPolicy) PrivacyPolicyDialog(onDismiss = { showPolicy = false })
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(Modifier.padding(16.dp)) { content() }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
