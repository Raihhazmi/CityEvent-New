package com.cityevent.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.model.EventModel
import com.cityevent.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CalendarDate(
    val dayName: String, // "Mon", "Tue"
    val dayNumber: String, // "12"
    val fullDate: String, // "2025-12-20"
    val displayLabel: String? = null // Untuk "Today", "Tmrrw"
)

class EventsViewModel(
    private val repository: EventRepository = EventRepository()
) : ViewModel() {

    private val _events = MutableStateFlow<List<EventModel>>(emptyList())
    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate = _selectedDate.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    val calendarDays = generateNext14Days()

    // Logika Filter
    val filteredEvents = combine(_events, _selectedDate, _selectedCategory) { events, date, category ->
        events.filter { event ->
            val isDateMatch = event.date.startsWith(date)
            val isCategoryMatch = category == "All" || event.category.equals(category, ignoreCase = true)
            isDateMatch && isCategoryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        fetchEvents()
    }

    fun fetchEvents() {
        viewModelScope.launch {
            try {
                val result = repository.getAllEvents()
                _events.value = result
            } catch (e: Exception) { }
        }
    }

    fun onDateSelected(date: String) { _selectedDate.value = date }
    fun onCategorySelected(category: String) { _selectedCategory.value = category }

    private fun getTodayDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(Date())
    }

    private fun generateNext14Days(): List<CalendarDate> {
        val list = mutableListOf<CalendarDate>()
        val calendar = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        // Helper untuk cek hari ini/besok
        val todayStr = dayFormat.format(Date())
        val calTomorrow = Calendar.getInstance()
        calTomorrow.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrowStr = dayFormat.format(calTomorrow.time)

        repeat(14) {
            val date = calendar.time
            val fullDate = dayFormat.format(date)

            // Logic Label "Today" / "Tomorrow"
            val label = when(fullDate) {
                todayStr -> "Today"
                tomorrowStr -> "Tmrrw"
                else -> SimpleDateFormat("EEE", Locale.getDefault()).format(date)
            }

            list.add(
                CalendarDate(
                    dayName = label,
                    dayNumber = SimpleDateFormat("dd", Locale.getDefault()).format(date),
                    fullDate = fullDate
                )
            )
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return list
    }
}