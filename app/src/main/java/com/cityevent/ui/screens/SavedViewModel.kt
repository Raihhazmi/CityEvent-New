package com.cityevent.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.model.EventModel
import com.cityevent.data.repository.AuthRepository
import com.cityevent.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SavedViewModel(
    private val repository: EventRepository = EventRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _savedEvents = MutableStateFlow<List<EventModel>>(emptyList())
    val savedEvents = _savedEvents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        fetchSavedEvents()
    }

    fun fetchSavedEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Ambil ID user yang login
                val userId = try { authRepository.getUserId() } catch (e: Exception) { null }

                if (userId != null) {
                    val events = repository.getSavedEvents(userId)
                    _savedEvents.value = events
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}