package com.example.eventgo.usecase

import com.example.eventgo.api.RetrofitClient
import com.example.eventgo.entity.Event
import com.example.eventgo.entity.EventResponse
import com.example.eventgo.entity.SingleEventResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EventUseCase {
    // CREATE: Tambah Event ke Laravel
    fun addEvent(event: Event, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        RetrofitClient.instance.createEvent(event).enqueue(object : Callback<SingleEventResponse> {
            override fun onResponse(call: Call<SingleEventResponse>, response: Response<SingleEventResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    onSuccess()
                } else {
                    onError(Exception("Gagal: ${response.message()}"))
                }
            }

            override fun onFailure(call: Call<SingleEventResponse>, t: Throwable) {
                onError(Exception("Error Koneksi: ${t.message}"))
            }
        })
    }

    // READ: Ambil Event (Bisa Search)
    fun getAllEvents(query: String? = null, userId: String? = null, onResult: (List<Event>) -> Unit) {
        RetrofitClient.instance.getAllEvents(query, userId).enqueue(object : Callback<EventResponse> {
            override fun onResponse(call: Call<EventResponse>, response: Response<EventResponse>) {
                if (response.isSuccessful) {
                    val events = response.body()?.data ?: emptyList()
                    onResult(events)
                } else {
                    onResult(emptyList())
                }
            }

            override fun onFailure(call: Call<EventResponse>, t: Throwable) {
                onResult(emptyList())
            }
        })
    }

    // READ BY ID: Ambil 1 Event
    fun getEventById(eventId: String, onResult: (Event?) -> Unit, onError: (Exception) -> Unit) {
        getAllEvents { events ->
            val event = events.find { it.id.toString() == eventId }
            if (event != null) {
                onResult(event)
            } else {
                onError(Exception("Event tidak ditemukan"))
            }
        }
    }

    // UPDATE: Edit Event
    fun updateEvent(event: Event, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val id = event.id ?: return onError(Exception("ID Kosong"))

        RetrofitClient.instance.updateEvent(id, event).enqueue(object : Callback<SingleEventResponse> {
            override fun onResponse(call: Call<SingleEventResponse>, response: Response<SingleEventResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    onSuccess()
                } else {
                    onError(Exception("Gagal Update: ${response.message()}"))
                }
            }

            override fun onFailure(call: Call<SingleEventResponse>, t: Throwable) {
                onError(Exception("Error Koneksi: ${t.message}"))
            }
        })
    }

    // DELETE: Hapus Event
    fun deleteEvent(eventId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        RetrofitClient.instance.deleteEvent(eventId).enqueue(object : Callback<SingleEventResponse> {
            override fun onResponse(call: Call<SingleEventResponse>, response: Response<SingleEventResponse>) {
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    onError(Exception("Gagal Hapus"))
                }
            }

            override fun onFailure(call: Call<SingleEventResponse>, t: Throwable) {
                onError(Exception("Error Koneksi: ${t.message}"))
            }
        })
    }
}