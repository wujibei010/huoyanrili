package com.daycal.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.daycal.app.R
import com.daycal.app.ui.components.CityInputCard
import com.daycal.app.ui.components.CurrentWeatherCard
import com.daycal.app.ui.components.HistoryDayRow
import com.daycal.app.ui.components.HistorySummaryCard
import com.daycal.app.ui.components.NoFutureNotice
import com.daycal.app.ui.components.RangeSelectorCard
import com.daycal.app.ui.components.WeatherErrorBlock
import com.daycal.app.ui.components.WeatherLoadingBlock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onBack: () -> Unit,
    onRefreshAction: (() -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.weather_title), style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "今日实况 · 历史回看",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回首页")
                    }
                },
                actions = {
                    IconButton(onClick = { onRefreshAction(viewModel::refreshAll) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "刷新天气")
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
            item { NoFutureNotice() }
            item { CityInputCard(cityInput = state.cityInput, onApply = viewModel::setCity) }

            item { WeatherSectionTitle("今日实况") }
            when {
                state.currentLoading -> item { WeatherLoadingBlock() }
                state.currentError != null -> item {
                    WeatherErrorBlock(state.currentError.orEmpty(), onRetry = { onRefreshAction(viewModel::loadCurrent) })
                }
                state.current != null -> item { CurrentWeatherCard(state.current!!) }
                else -> item {
                    WeatherErrorBlock("暂无实况数据", onRetry = { onRefreshAction(viewModel::loadCurrent) })
                }
            }

            item { WeatherSectionTitle("历史天气") }
            item {
                RangeSelectorCard(
                    rangeDays = state.rangeDays,
                    customStart = state.customStart,
                    customEnd = state.customEnd,
                    onPreset = viewModel::selectPreset,
                    onCustom = viewModel::setCustomRange
                )
            }
            when {
                state.historyLoading -> item { WeatherLoadingBlock() }
                state.historyError != null -> item {
                    WeatherErrorBlock(state.historyError.orEmpty(), onRetry = { onRefreshAction(viewModel::loadHistory) })
                }
                state.history != null -> {
                    item { HistorySummaryCard(state.history!!.summary) }
                    val days = state.history!!.daily
                    if (days.isEmpty()) {
                        item {
                            Text(
                                text = "这个区间没有历史天气数据",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(days, key = { it.date }) { day -> HistoryDayRow(day) }
                    }
                }
            }
            item { Spacer(Modifier.height(48.dp)) }
        }
    }
}

@Composable
private fun WeatherSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    )
}
