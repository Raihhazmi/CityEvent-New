package com.cityevent.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.model.EventModel
import com.cityevent.data.repository.AuthRepository
import com.cityevent.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EventDetailViewModel(
    private val repository: EventRepository = EventRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _event = MutableStateFlow<EventModel?>(null)
    val event = _event.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _deleteStatus = MutableStateFlow<Boolean?>(null)
    val deleteStatus = _deleteStatus.asStateFlow()

    // Status Bookmark
    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked = _isBookmarked.asStateFlow()

    fun loadEvent(eventId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getEventById(eventId)
            _event.value = result

            // Cek status bookmark jika user login
            try {
                val userId = authRepository.getUserId()
                _isBookmarked.value = repository.isBookmarked(userId, eventId)
            } catch (e: Exception) {
                _isBookmarked.value = false
            }

            _isLoading.value = false
        }
    }

    fun toggleBookmark() {
        val currentEvent = _event.value ?: return
        viewModelScope.launch {
            try {
                val userId = authRepository.getUserId()
                // Update state UI dulu biar responsif
                _isBookmarked.value = !_isBookmarked.value

                // Update ke database
                val newState = repository.toggleBookmark(userId, currentEvent.id)
                _isBookmarked.value = newState // Sinkronkan hasil asli
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val success = repository.deleteEvent(eventId)
            _deleteStatus.value = success
            _isLoading.value = false
        }
    }

    fun resetDeleteStatus() { _deleteStatus.value = null }
}