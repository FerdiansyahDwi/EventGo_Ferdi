package com.example.eventgo.usecase

import com.example.eventgo.api.RetrofitClient
import com.example.eventgo.entity.Order
import com.example.eventgo.entity.OrderListResponse
import com.example.eventgo.entity.SingleOrderResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderUseCase {

    // 1. CREATE: Kirim Pesanan ke Laravel
    fun addOrder(order: Order, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        RetrofitClient.instance.createOrder(order).enqueue(object : Callback<SingleOrderResponse> {
            override fun onResponse(call: Call<SingleOrderResponse>, response: Response<SingleOrderResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    onSuccess()
                } else {
                    onError(Exception("Gagal Order: ${response.message()}"))
                }
            }

            override fun onFailure(call: Call<SingleOrderResponse>, t: Throwable) {
                onError(Exception("Error Koneksi: ${t.message}"))
            }
        })
    }

    // 2. READ: Ambil Tiket Saya dari Laravel
    fun getOrdersForUser(userId: String, onResult: (List<Order>) -> Unit) {
        RetrofitClient.instance.getUserOrders(userId).enqueue(object : Callback<OrderListResponse> {
            override fun onResponse(call: Call<OrderListResponse>, response: Response<OrderListResponse>) {
                if (response.isSuccessful) {
                    val orders = response.body()?.data ?: emptyList()
                    onResult(orders)
                } else {
                    onResult(emptyList())
                }
            }

            override fun onFailure(call: Call<OrderListResponse>, t: Throwable) {
                onResult(emptyList())
            }
        })
    }
}