package com.cityevent.ui.screens

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.model.EventModel
import com.cityevent.data.repository.AuthRepository
import com.cityevent.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubmitEventViewModel(
    private val repository: EventRepository = EventRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    // --- FORM STATE ---
    var title = MutableStateFlow("")
    var description = MutableStateFlow("")
    var locationName = MutableStateFlow("")
    var mapsLink = MutableStateFlow("")
    var category = MutableStateFlow("Music")

    // Date & Time
    var selectedDate = MutableStateFlow("")
    var selectedTime = MutableStateFlow("")

    // Image
    private val _imageUri = MutableStateFlow<Uri?>(null)
    val imageUri = _imageUri.asStateFlow()

    // Status
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _uploadStatus = MutableStateFlow<Boolean?>(null)
    val uploadStatus = _uploadStatus.asStateFlow()

    fun onImageSelected(uri: Uri?) {
        _imageUri.value = uri
    }

    fun submitEvent(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1. Validasi Input
                if (title.value.isEmpty() || selectedDate.value.isEmpty() || selectedTime.value.isEmpty()) {
                    _isLoading.value = false
                    return@launch
                }

                // 2. Upload Gambar (Jika ada)
                var posterId = ""
                if (_imageUri.value != null) {
                    val uploadedId = repository.uploadPoster(context, _imageUri.value!!)

                    // CEK DISINI: Kalau gagal upload, STOP proses!
                    if (uploadedId == null) {
                        _isLoading.value = false
                        // (Opsional) Kamu bisa buat state error message khusus biar muncul di UI
                        android.widget.Toast.makeText(context, "Gagal upload gambar. Cek koneksi/permission.", android.widget.Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    posterId = uploadedId
                }

                // 3. Format Tanggal
                val finalDate = "${selectedDate.value}T${selectedTime.value}:00.000+00:00"

                // 4. Get User ID (FIXED: Sekarang fungsi ini ada di AuthRepository)
                val userId = try { authRepository.getUserId() } catch (e: Exception) { "anonymous" }

                // 5. Buat Model
                val newEvent = EventModel(
                    id = "",
                    title = title.value,
                    description = description.value,
                    date = finalDate,
                    locationName = locationName.value,
                    mapsLink = mapsLink.value,
                    category = category.value,
                    posterId = posterId,
                    createdBy = userId
                )

                // 6. Kirim ke Database
                val success = repository.createEvent(newEvent)
                _uploadStatus.value = success

            } catch (e: Exception) {
                e.printStackTrace()
                _uploadStatus.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetStatus() {
        _uploadStatus.value = null
    }
}