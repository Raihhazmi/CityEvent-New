package com.cityevent.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.model.EventModel
import com.cityevent.data.repository.AuthRepository
import com.cityevent.data.repository.EventRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeViewModel(
    private val repository: EventRepository = EventRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _events = MutableStateFlow<List<EventModel>>(emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // --- LOKASI PENGGUNA ---
    private val _currentCity = MutableStateFlow("Detecting...")
    val currentCity = _currentCity.asStateFlow()

    // Koordinat User (Latitude, Longitude)
    private val _userLocation = MutableStateFlow<Location?>(null)

    // --- SEARCH ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Trending")
    val selectedCategory = _selectedCategory.asStateFlow()

    // --- LOGIKA 1: TODAY'S EVENTS (MURNI WAKTU) ---
    val todayEvents = _events.combine(MutableStateFlow(Unit)) { events, _ ->
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = formatter.format(Date())
        events.filter { it.date.startsWith(today) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- LOGIKA 2: NEARBY EVENTS (JARAK CERDAS) ---
    val nearbyEvents = combine(_events, _userLocation, _searchQuery, _selectedCategory) { events, userLoc, query, category ->
        // 1. Jika User belum ada lokasi, tampilkan semua (daripada kosong)
        if (userLoc == null) return@combine events

        // 2. Hitung jarak untuk setiap event
        val eventsWithDistance = events.map { event ->
            val eventLoc = getEventLocation(event)
            val distanceInMeters = userLoc.distanceTo(eventLoc)
            Pair(event, distanceInMeters)
        }

        // 3. Filter Radius (Misal: 50 KM)
        var filtered = eventsWithDistance.filter { (_, distance) ->
            distance <= 50000 // 50 KM Radius
        }

        // 4. FALLBACK: Jika kosong dalam 50km, ambil 5 event terdekat berapapun jaraknya
        if (filtered.isEmpty()) {
            filtered = eventsWithDistance.sortedBy { it.second }.take(5)
        }

        // 5. Filter Search & Category
        filtered.map { it.first }.filter { event ->
            val isSearchMatch = event.title.contains(query, ignoreCase = true) ||
                    event.category.contains(query, ignoreCase = true)
            val isCategoryMatch = category == "Trending" ||
                    event.category.equals(category, ignoreCase = true)
            isSearchMatch && isCategoryMatch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        fetchAllEvents()
    }

    fun fetchAllEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.getAllEvents()
                _events.value = result
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- GPS SYSTEM ---
    @SuppressLint("MissingPermission")
    fun detectUserLocation(context: Context) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                _userLocation.value = location // Simpan Koordinat

                // Reverse Geocoding (Dapatkan Nama Kota)
                viewModelScope.launch(Dispatchers.IO) {
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val city = addresses[0].subAdminArea ?: addresses[0].locality ?: "Unknown"
                            withContext(Dispatchers.Main) {
                                _currentCity.value = city.replace("Kota ", "").replace("Kabupaten ", "")
                            }
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                }
            }
        }
    }

    // Helper: Tebak Lokasi Event (Dari Nama Kota karena googleMapsLink mungkin tidak ada)
    private fun getEventLocation(event: EventModel): Location {
        val targetLocation = Location("target")

        // Logika Fallback Koordinat berdasarkan Nama Kota di 'locationName'
        // Ini solusi sementara jika tidak ada field koordinat di database
        if (event.locationName.contains("Banjarbaru", true)) {
            targetLocation.latitude = -3.4404
            targetLocation.longitude = 114.8305
        } else if (event.locationName.contains("Banjarmasin", true)) {
            targetLocation.latitude = -3.3194
            targetLocation.longitude = 114.5908
        } else if (event.locationName.contains("Martapura", true)) {
            targetLocation.latitude = -3.4167
            targetLocation.longitude = 114.8500
        } else {
            // Default jauh biar masuk urutan akhir
            targetLocation.latitude = 0.0
            targetLocation.longitude = 0.0
        }

        return targetLocation
    }

    // --- FUNGSI UPDATE LOKASI MANUAL (FIXED) ---
    fun updateLocationManual(newCity: String) {
        _currentCity.value = newCity
        // Di sini kita bisa set _userLocation secara manual juga (Mocking)
        val mockLoc = Location("manual").apply {
            when(newCity) {
                "Banjarbaru" -> { latitude = -3.4404; longitude = 114.8305 }
                "Banjarmasin" -> { latitude = -3.3194; longitude = 114.5908 }
                // Tambahkan kota lain jika perlu
                else -> { latitude = -3.4404; longitude = 114.8305 } // Default ke Banjarbaru
            }
        }
        _userLocation.value = mockLoc
    }

    fun onSearchQueryChanged(query: String) { _searchQuery.value = query }
    fun onCategorySelected(category: String) { _selectedCategory.value = category }
}