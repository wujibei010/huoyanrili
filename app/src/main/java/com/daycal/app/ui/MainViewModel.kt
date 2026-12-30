package com.daycal.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.daycal.app.data.CountdownEvent
import com.daycal.app.data.EventRepository
import com.daycal.app.util.CountdownCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

class MainViewModel(private val repository: EventRepository) : ViewModel() {

    val events: StateFlow<List<CountdownEvent>> = repository.events

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _displayMonth = MutableStateFlow(YearMonth.now())
    val displayMonth: StateFlow<YearMonth> = _displayMonth.asStateFlow()

    val heroEvent: StateFlow<CountdownEvent?> = repository.events
        .map { list -> list.sortedBy { it.targetMillis }.let { sorted ->
            sorted.firstOrNull { it.pinned } ?: pickNearestUpcoming(sorted)
        } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        if (YearMonth.from(date) != _displayMonth.value) _displayMonth.value = YearMonth.from(date)
    }

    fun changeMonth(offset: Long) {
        _displayMonth.value = _displayMonth.value.plusMonths(offset)
    }

    fun addEvent(
        title: String,
        date: LocalDate,
        hour: Int,
        minute: Int,
        hasTime: Boolean,
        emoji: String,
        colorIndex: Int
    ) {
        val target = if (hasTime) com.daycal.app.util.CalendarUtils.millisOf(date, hour, minute)
        else com.daycal.app.util.CalendarUtils.startOfDayMillis(date)
        repository.add(
            CountdownEvent(
                id = UUID.randomUUID().toString(),
                title = title.ifBlank { "未命名倒数" },
                targetMillis = target,
                hasTime = hasTime,
                emoji = emoji,
                colorIndex = colorIndex
            )
        )
    }

    fun updateEvent(event: CountdownEvent) = repository.update(event)

    fun deleteEvent(id: String) = repository.remove(id)

    fun togglePin(event: CountdownEvent) = repository.setPinned(event.id, !event.pinned)

    /** 按到期时间排序，用于首页列表；已过期的排到最后。 */
    fun orderedEvents(list: List<CountdownEvent>, nowMillis: Long): List<CountdownEvent> =
        list.sortedWith(compareBy<CountdownEvent> { CountdownCalculator.sortKey(it, nowMillis) < 0 }
            .thenBy { CountdownCalculator.sortKey(it, nowMillis) })

    private fun pickNearestUpcoming(sorted: List<CountdownEvent>): CountdownEvent? {
        val now = System.currentTimeMillis()
        return sorted.firstOrNull { it.targetMillis >= now } ?: sorted.lastOrNull()
    }

    companion object {
        fun factory(repository: EventRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    MainViewModel(repository) as T
            }
    }
}
