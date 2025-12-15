package com.example.eventgo.entity

import com.google.gson.annotations.SerializedName

data class Event(
    @SerializedName("id")
    var id: String? = null,

    @SerializedName("title")
    var title: String = "",

    @SerializedName("date")
    var date: String = "",

    @SerializedName("location")
    var location: String = "",

    @SerializedName("price")
    var price: Double = 0.0,

    @SerializedName("description")
    var description: String = "",

    @SerializedName("image_url")
    var imageUrl: String = "",

    @SerializedName("is_favorited")
    var isFavorited: Boolean = false,

    @SerializedName("latitude")
    var latitude: Double? = 0.0,

    @SerializedName("longitude")
    var longitude: Double? = 0.0
)