package com.cityevent.data.model

data class UserModel(
    val userId: String,   // ID dari Appwrite Auth [cite: 30, 82]
    val name: String,     // Nama lengkap user [cite: 31]
    val email: String,    // Email user [cite: 36]
    val city: String,     // Kota pilihan user untuk filter Home [cite: 39, 101]
    val createdAt: String // Tanggal bergabung [cite: 41]
)