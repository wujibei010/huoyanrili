package com.daycal.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daycal.app.data.CountdownEvent
import com.daycal.app.ui.components.EventEditorSheet
import com.daycal.app.ui.components.EventRow
import com.daycal.app.ui.components.HeroCountdownCard
import com.daycal.app.ui.components.MiniWidgets
import com.daycal.app.ui.components.MonthCalendarCard
import com.daycal.app.ui.components.SelectedDayWeatherCard
import com.daycal.app.util.CalendarUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onEventsChanged: () -> Unit,
    onOpenWeather: () -> Unit,
    onWeatherRetry: (() -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val events by viewModel.events.collectAsState()
    val nowMillis by viewModel.nowMillis.collectAsState()
    val hero by viewModel.heroEvent.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val displayMonth by viewModel.displayMonth.collectAsState()

    val appContext = LocalContext.current.applicationContext
    val dayWeatherViewModel: SelectedDayWeatherViewModel = viewModel(
        factory = SelectedDayWeatherViewModel.factory(appContext)
    )
    val dayWeatherState by dayWeatherViewModel.state.collectAsState()
    LaunchedEffect(selectedDate) { dayWeatherViewModel.load(selectedDate) }

    var showEditor by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CountdownEvent?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(events) { onEventsChanged() }

    fun openCreate() {
        editingEvent = null
        showEditor = true
    }

    fun openEdit(event: CountdownEvent) {
        editingEvent = event
        showEditor = true
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("倒数日历", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${CalendarUtils.formatFullDate(CalendarUtils.today())} · ${CalendarUtils.weekdayCn(CalendarUtils.today())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索倒数日")
                    }
                    IconButton(onClick = onOpenWeather) {
                        Icon(Icons.Default.Cloud, contentDescription = "查看天气")
                    }
                    IconButton(onClick = { openCreate() }) {
                        Icon(Icons.Default.Add, contentDescription = "新建倒数日")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { openCreate() }) {
                Icon(Icons.Default.Add, contentDescription = "新建倒数日")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showSearch) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("搜索倒数日") },
                        placeholder = { Text("按标题或图标搜索") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                HeroCountdownCard(
                    event = hero,
                    nowMillis = nowMillis,
                    onEdit = ::openEdit,
                    onCreate = ::openCreate
                )
            }
            item { SectionTitle("小组件") }
            item {
                MiniWidgets(
                    events = events,
                    nowMillis = nowMillis,
                    onCreate = ::openCreate
                )
            }
            item { SectionTitle("日历") }
            item {
                MonthCalendarCard(
                    month = displayMonth,
                    selectedDate = selectedDate,
                    events = events,
                    onSelectDate = viewModel::selectDate,
                    onMonthChange = viewModel::changeMonth,
                    onAddOnSelectedDate = {
                        viewModel.selectDate(selectedDate)
                        openCreate()
                    }
                )
            }
            item {
                SelectedDayWeatherCard(
                    state = dayWeatherState,
                    onRetry = { onWeatherRetry { dayWeatherViewModel.load(selectedDate) } },
                    onOpenWeather = onOpenWeather
                )
            }
            val ordered = viewModel.orderedEvents(events, nowMillis).filter {
                searchQuery.isBlank() ||
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.emoji.contains(searchQuery)
            }
            item { SectionTitle(if (searchQuery.isBlank()) "全部倒数 · ${events.size}" else "搜索结果 · ${ordered.size}") }

            if (ordered.isEmpty()) {
                item {
                    Text(
                        text = if (searchQuery.isBlank()) "还没有倒数日，点右下角 + 添加一个吧" else "没有找到匹配的倒数日",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                items(ordered, key = { it.id }) { event ->
                    EventRow(
                        event = event,
                        nowMillis = nowMillis,
                        onEdit = ::openEdit,
                        onTogglePin = viewModel::togglePin,
                        onDelete = { viewModel.deleteEvent(it.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showEditor) {
        EventEditorSheet(
            event = editingEvent,
            initialDate = selectedDate,
            onDismiss = { showEditor = false },
            onSave = { title, date, hour, minute, hasTime, emoji, colorIndex ->
                viewModel.addEvent(title, date, hour, minute, hasTime, emoji, colorIndex)
                viewModel.selectDate(date)
                showEditor = false
            },
            onUpdate = { event ->
                viewModel.updateEvent(event)
                showEditor = false
            },
            onDelete = { id ->
                viewModel.deleteEvent(id)
                showEditor = false
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(width = 4.dp, height = 18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
