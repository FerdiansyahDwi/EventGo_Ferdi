package com.example.eventgo.api

import com.example.eventgo.entity.Event
import com.example.eventgo.entity.EventResponse
import com.example.eventgo.entity.Order
import com.example.eventgo.entity.OrderListResponse
import com.example.eventgo.entity.SingleEventResponse
import com.example.eventgo.entity.SingleOrderResponse
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // Ambil semua event
    @GET("events")
    fun getAllEvents(): Call<EventResponse>

    // Tambah event baru
    @POST("events")
    fun createEvent(@Body event: Event): Call<SingleEventResponse>

    // Update event (Butuh ID)
    @PUT("events/{id}")
    fun updateEvent(@Path("id") id: String, @Body event: Event): Call<SingleEventResponse>

    // Hapus event (Butuh ID)
    @DELETE("events/{id}")
    fun deleteEvent(@Path("id") id: String): Call<SingleEventResponse>

    // Ambil Tiket User
    @GET("orders")
    fun getUserOrders(@Query("user_id") userId: String): Call<OrderListResponse>

    // Buat Pesanan Baru
    @POST("orders")
    fun createOrder(@Body order: Order): Call<SingleOrderResponse>

    // Ambil semua event (Bisa pakai search query, default null)
    @GET("events")
    fun getAllEvents(
        @Query("search") search: String? = null,
        @Query("user_id") userId: String? = null
    ): Call<EventResponse>

    @GET("favorites") fun getFavorites(@Query("user_id") userId: String): Call<EventResponse>

    @FormUrlEncoded
    @POST("favorites/toggle")
    fun toggleFavorite(
        @Field("user_id") userId: String,
        @Field("event_id") eventId: String
    ): Call<SingleEventResponse>
}