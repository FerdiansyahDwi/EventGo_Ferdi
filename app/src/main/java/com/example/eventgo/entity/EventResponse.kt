package com.example.eventgo.entity

import com.google.gson.annotations.SerializedName

// Untuk menangkap list event (GET All)
data class EventResponse(
    val success: Boolean,
    val message: String,
    val data: List<Event>
)

// Untuk menangkap satu event (POST, PUT)
data class SingleEventResponse(
    val success: Boolean,
    val message: String,

    val data: Event? = null,

    @SerializedName("is_favorited")
    val isFavorited: Boolean = false
)