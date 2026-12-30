package com.daycal.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.daycal.app.data.AppSettings
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

private val PERMISSIONS = listOf(
    "联网（INTERNET）" to "仅用于向 uapis.cn 请求今日实况与历史天气，不上传你的倒数日、节日或生日数据。",
    "通知（POST_NOTIFICATIONS）" to "用于倒数日到期提醒、通知栏常驻卡片、生日祝福和天气变化提醒。",
    "开机自启广播（RECEIVE_BOOT_COMPLETED）" to "开机后重新安排后台检查任务、恢复常驻通知并刷新桌面小组件。",
    "后台任务相关权限" to "WorkManager 合并引入的 WAKE_LOCK、ACCESS_NETWORK_STATE、FOREGROUND_SERVICE，用于每 15 分钟检查提醒、每 3 小时检查天气变化。"
)

private val POLICY_POINTS = listOf(
    "本地存储：倒数日、节日设置、生日与所有偏好都只存在本机应用私有目录，不上传服务器，没有账号体系。",
    "第三方天气服务：查询天气时会连接 uapis.cn，对方可能看到你的网络出口 IP；不填写城市时会按该 IP 自动定位。",
    "生日信息：只保存「月-日」用于每年生日当天发送祝福，不收集出生年份，也不会离开设备。",
    "通知：所有通知都在本机生成，不经过任何推送服务器。",
    "数据删除：卸载应用或清除应用数据会删除全部本地数据，目前不提供云备份。"
)

/** 首次启动门禁：未同意协议不能进入；同意后首次询问生日。 */
@Composable
fun OnboardingGate(
    settings: AppSettings,
    onExit: () -> Unit,
    content: @Composable () -> Unit
) {
    val state by settings.state.collectAsState()
    var showPermissions by remember { mutableStateOf(false) }

    when {
        !state.privacyAccepted -> PrivacyAgreementDialog(
            onAgree = settings::acceptPrivacy,
            onExit = onExit,
            onShowPermissions = { showPermissions = true }
        )
        state.birthday.isEmpty() && !state.birthdaySkipped -> BirthdayIntroDialog(
            onSave = settings::setBirthday,
            onSkip = { settings.setBirthday("") }
        )
        else -> content()
    }

    if (showPermissions) {
        PermissionInfoDialog(onDismiss = { showPermissions = false })
    }
}

@Composable
fun PrivacyAgreementDialog(
    onAgree: () -> Unit,
    onExit: () -> Unit,
    onShowPermissions: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("隐私政策与服务协议", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "开始使用前，请先了解我们如何处理你的数据",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    POLICY_POINTS.forEachIndexed { index, point ->
                        Row {
                            Text(
                                "${index + 1}. ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(point, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "继续使用即表示你已阅读并同意以上内容。不同意可点击「退出应用」关闭本应用。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onShowPermissions) { Text("查看权限使用说明") }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f)) {
                        Text("退出应用")
                    }
                    Button(onClick = onAgree, modifier = Modifier.weight(1f)) {
                        Text("同意并继续")
                    }
                }
            }
        }
    }
}

@Composable
private fun BirthdayIntroDialog(
    onSave: (String) -> Unit,
    onSkip: () -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("🎂 你的生日是哪天？", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "只记录月和日，不收集出生年份。每年这一天会给你发一条生日祝福通知，生日倒数小组件也会用到。",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "之后随时可以在「设置」里修改或补填。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onSkip, modifier = Modifier.weight(1f)) { Text("暂不填写") }
                    Button(onClick = { showPicker = true }, modifier = Modifier.weight(1f)) {
                        Text("选择日期")
                    }
                }
            }
        }
    }
    if (showPicker) {
        BirthdayPickerDialog(
            onConfirm = { onSave(it) },
            onDismiss = { showPicker = false }
        )
    }
}

/** 生日日期选择：只取月-日，年份不保存。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayPickerDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = pickerState.selectedDateMillis ?: return@TextButton
                val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                onConfirm(String.format(Locale.CHINA, "%02d-%02d", date.monthValue, date.dayOfMonth))
            }) { Text("确定") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    ) {
        DatePicker(state = pickerState, title = { Text("选择生日（只记录月日）") })
    }
}

/** 设置页随时可回看的隐私政策与服务协议全文。 */
@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("隐私政策与服务协议", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    POLICY_POINTS.forEachIndexed { index, point ->
                        Row {
                            Text(
                                "${index + 1}. ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(point, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("我知道了") }
            }
        }
    }
}

/** 权限使用说明：首次启动与设置页共用。 */
@Composable
fun PermissionInfoDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(24.dp)) {
                Text("权限使用说明", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "本应用不申请位置、通讯录、存储、相机或麦克风权限。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PERMISSIONS.forEach { (name, usage) ->
                        Column {
                            Text(name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(2.dp))
                            Text(usage, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("我知道了") }
            }
        }
    }
}
