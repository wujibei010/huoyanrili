package com.daycal.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.daycal.app.data.Season
import com.daycal.app.data.SolarTermData
import com.daycal.app.data.TermOccurrence
import com.daycal.app.ui.components.TermIllustration
import com.daycal.app.util.CalendarUtils
import java.time.LocalDate

/** 二十四节气：独立页签，内置只读资料 + 每个节气一张专属插画。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolarTermScreen(onAddToCountdown: (com.daycal.app.data.SolarTerm, LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val today = LocalDate.now()
    val occurrences = remember(today) { SolarTermData.occurrences(today) }
    val nearest = remember(today) { SolarTermData.nearest(today) }
    val next = remember(today) { SolarTermData.next(today) }
    var season by remember { mutableStateOf<Season?>(null) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<TermOccurrence?>(null) }

    val filtered = occurrences.filter { item ->
        (season == null || item.term.season == season) &&
            (query.isBlank() || item.term.name.contains(query) ||
                item.term.pinyin.contains(query, ignoreCase = true) ||
                item.term.summary.contains(query) ||
                item.term.custom.contains(query))
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("二十四节气", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "内置 24 节气 · 每个节气一张专属插画",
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
            item { NearestTermHero(nearest, next) }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = season == null,
                        onClick = { season = null },
                        label = { Text("全部") }
                    )
                    Season.values().forEach { item ->
                        FilterChip(
                            selected = season == item,
                            onClick = { season = item },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("搜索节气") },
                    placeholder = { Text("名称、拼音、习俗或关键词") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (season == null) "二十四节气 · ${filtered.size} 个"
                        else "${season!!.label}季 · ${filtered.size} 个 · ${season!!.hint}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            items(filtered.chunked(2), key = { row -> row.first().term.index }) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { item ->
                        TermGridCard(
                            item = item,
                            isNearest = item.term.index == nearest.term.index,
                            onClick = { selected = item },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item { SolarTermSongCard() }
            item {
                Text(
                    text = "节气日期按常年公历近似值展示（与真实交节时刻最多相差 1~2 天），" +
                        "仅用于查看与倒数，不作天文历法精确数据使用。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            item { Spacer(Modifier.height(48.dp)) }
        }
    }

    val target = selected
    if (target != null) {
        TermDetailDialog(item = target, isNearest = target.term.index == nearest.term.index, onAdd = {
            val today = LocalDate.now()
            val thisYear = LocalDate.of(today.year, target.term.month, target.term.day)
            val date = if (thisYear.isBefore(today)) thisYear.plusYears(1) else thisYear
            onAddToCountdown(target.term, date)
            selected = null
        }) { selected = null }
    }
}

@Composable
private fun NearestTermHero(nearest: TermOccurrence, next: TermOccurrence?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TermIllustration(
                term = nearest.term,
                modifier = Modifier.size(width = 118.dp, height = 168.dp),
                emojiSize = 78.dp
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "★ 离当前日期最近",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = nearest.term.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${nearest.term.pinyin} · ${nearest.term.season.label}季第 ${nearest.term.index % 6 + 1} 个节气",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = nearest.distanceText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${CalendarUtils.formatFullDate(nearest.date)} · ${CalendarUtils.weekdayCn(nearest.date)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (next != null && next.term.index != nearest.term.index) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "下一个节气：${next.term.name}（${next.distanceText}）",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = nearest.term.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3
                )
            }
        }
    }
}

@Composable
private fun TermGridCard(
    item: TermOccurrence,
    isNearest: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box {
            TermIllustration(
                term = item.term,
                modifier = Modifier.fillMaxWidth().height(112.dp),
                emojiSize = 60.dp
            )
            if (isNearest) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "最近",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.term.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${item.term.index + 1}/24",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.term.approxDateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.distanceText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isNearest) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SolarTermSongCard() {
    val gradient = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.tertiaryContainer
        )
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(20.dp)
        ) {
            Text(
                text = "二十四节气歌",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = SolarTermData.SONG,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TermDetailDialog(item: TermOccurrence, isNearest: Boolean, onAdd: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onAdd) { Text("添加到倒数日") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${item.term.emoji} ${item.term.name}")
                if (isNearest) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "离当前日期最近",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                TermIllustration(
                    term = item.term,
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                    emojiSize = 76.dp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${item.term.pinyin} · ${item.term.season.label}季 · 第 ${item.term.index + 1} 个节气",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                DetailLine("最近日期", "${CalendarUtils.formatFullDate(item.date)}（${item.term.approxDateLabel}）")
                Text("添加倒数日时使用下一次节气的近似日期。", style = MaterialTheme.typography.labelSmall)
                DetailLine("距今天数", item.distanceText)
                Spacer(Modifier.height(10.dp))
                Text(item.term.summary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                DetailBlock("三候", item.term.phenology)
                DetailBlock("习俗", item.term.custom)
                DetailBlock("节令诗句", item.term.poem)
            }
        }
    )
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp)
        )
        Text(text = value, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun DetailBlock(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
    Spacer(Modifier.height(8.dp))
}
