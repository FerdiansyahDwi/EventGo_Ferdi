package com.example.eventgo.entity

import com.google.gson.annotations.SerializedName

data class Order(
    // ID dari Laravel (Integer/Long)
    @SerializedName("id")
    var id: Long? = null,

    @SerializedName("user_id")
    var userId: String = "",

    @SerializedName("event_id")
    var eventId: Long = 0,

    @SerializedName("buyer_name")
    var buyerName: String = "",

    @SerializedName("buyer_email")
    var buyerEmail: String = "",

    @SerializedName("quantity")
    var quantity: Int = 1,

    @SerializedName("total_price")
    var totalPrice: Double = 0.0,

    @SerializedName("status")
    var status: String = "paid",

    // Data Event yang dikirim Laravel (Relasi)
    @SerializedName("event")
    var eventData: Event? = null
)