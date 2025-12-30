package com.cityevent.data.model

data class EventModel(
    // 1. ID Dokumen dari Appwrite (otomatis dibuat oleh sistem)
    val id: String = "",

    // 2. Nama event [cite: 48]
    val title: String,

    // 3. Deskripsi lengkap acara [cite: 51]
    val description: String,

    // 4. Tanggal & Waktu (disimpan sebagai String agar mudah diformat) [cite: 54, 57]
    val date: String,

    // 5. Nama tempat pelaksanaan [cite: 59]
    val locationName: String,

    // 6. Link untuk membuka Google Maps Intent [cite: 62, 111]
    val mapsLink: String,

    // 7. Kategori untuk filter (Music, Art, dll) [cite: 65, 102]
    val category: String,

    // 8. ID gambar yang diupload ke Appwrite Storage [cite: 68, 114]
    val posterId: String,

    // 9. User ID pembuat untuk fitur "Event Saya" [cite: 71, 118]
    val createdBy: String
)