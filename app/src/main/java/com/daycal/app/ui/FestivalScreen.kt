package com.daycal.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycal.app.data.Festival
import com.daycal.app.data.FestivalCategory
import com.daycal.app.data.FestivalData
import com.daycal.app.data.UpcomingFestival
import com.daycal.app.ui.theme.CoralAccent
import com.daycal.app.ui.theme.IndigoPrimary
import com.daycal.app.ui.theme.VioletAccent
import com.daycal.app.util.CalendarUtils
import java.time.LocalDate

/** 节日是独立功能：内置只读数据，与用户自建的倒数日互不混杂。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FestivalScreen(
    onAddToCountdown: (Festival, LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val upcoming = remember(today) { FestivalData.upcoming(today) }
    var category by remember { mutableStateOf<FestivalCategory?>(null) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<UpcomingFestival?>(null) }

    val filtered = upcoming.filter { item ->
        (category == null || item.festival.category == category) &&
            (query.isBlank() || item.festival.name.contains(query) ||
                item.festival.description.contains(query))
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("节日", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "内置 ${FestivalData.all.size} 个节日 · 与倒数日分开查看",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { NextFestivalHero(upcoming.firstOrNull()) }
            item {
                Text("节日分类", style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = category == null,
                        onClick = { category = null },
                        label = { Text("全部") },
                        modifier = Modifier.weight(1f)
                    )
                    FestivalCategory.values().forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.label.take(2)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("搜索节日") },
                    placeholder = { Text("名称或关键词") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text(
                    text = "按距离今天排序 · ${filtered.size} 个",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(filtered, key = { it.festival.id }) { item ->
                FestivalRow(item, onClick = { selected = item })
            }
            item { Spacer(Modifier.height(48.dp)) }
        }
    }

    val target = selected
    if (target != null) {
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("加入我的倒数日") },
            text = {
                Text(
                    "把「${target.festival.name}」(${CalendarUtils.formatFullDate(target.date)}) 添加为一个新的倒数日？" +
                        "节日列表本身不会改变。"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddToCountdown(target.festival, target.date)
                    selected = null
                }) { Text("添加") }
            },
            dismissButton = {
                TextButton(onClick = { selected = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun NextFestivalHero(next: UpcomingFestival?) {
    val gradient = Brush.linearGradient(listOf(IndigoPrimary, VioletAccent, CoralAccent))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(24.dp)
        ) {
            if (next == null) {
                Text("暂无节日数据", color = Color.White)
            } else {
                Column {
                    Text("下一个节日", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(next.festival.emoji, fontSize = 40.sp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = next.festival.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (next.daysLeft == 0L) "就是今天" else "还有 ${next.daysLeft} 天",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${CalendarUtils.formatFullDate(next.date)} · ${CalendarUtils.weekdayCn(next.date)} · ${next.festival.category.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FestivalRow(item: UpcomingFestival, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(item.festival.emoji, fontSize = 23.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.festival.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${item.festival.description} · ${item.festival.category.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = "${CalendarUtils.formatShortDate(item.date)} · ${CalendarUtils.weekdayCn(item.date)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (item.daysLeft == 0L) "今天" else "${item.daysLeft} 天",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("剩余", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
