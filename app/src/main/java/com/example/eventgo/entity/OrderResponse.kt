package com.example.eventgo.entity

import com.google.gson.annotations.SerializedName

// Untuk menangkap LIST order (Halaman Tiket Saya)
data class OrderListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Order>
)

// Untuk menangkap SATU order (Setelah pesan tiket)
data class SingleOrderResponse(
    val success: Boolean,
    val message: String,
    val data: Order
)