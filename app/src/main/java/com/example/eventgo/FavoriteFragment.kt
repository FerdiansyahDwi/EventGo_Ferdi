package com.example.eventgo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventgo.adapter.EventAdapter
import com.example.eventgo.api.RetrofitClient
import com.example.eventgo.databinding.ActivityFavoriteFragmentBinding
import com.example.eventgo.entity.EventResponse
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FavoriteFragment : Fragment() {

    private lateinit var binding: ActivityFavoriteFragmentBinding
    private lateinit var adapter: EventAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = ActivityFavoriteFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if(userId == null) return

        adapter = EventAdapter(requireContext(), mutableListOf(), userId, onRemoveItem = { position ->
            adapter.removeItem(position)
            checkEmptyState()
        })
        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavorites.adapter = adapter

        loadFavorites(userId)
    }

    private fun loadFavorites(userId: String) {
        RetrofitClient.instance.getFavorites(userId).enqueue(object : Callback<EventResponse> {
            override fun onResponse(call: Call<EventResponse>, response: Response<EventResponse>) {
                if (response.isSuccessful) {
                    val events = response.body()?.data ?: emptyList()
                    events.forEach { it.isFavorited = true }

                    adapter.updateData(events)
                    checkEmptyState()
                }
            }
            override fun onFailure(call: Call<EventResponse>, t: Throwable) {
                Toast.makeText(context, "Gagal memuat favorit", Toast.LENGTH_SHORT).show()
                checkEmptyState()
            }
        })
    }

    private fun checkEmptyState() {
        if (adapter.itemCount > 0) {
            binding.rvFavorites.visibility = View.VISIBLE
            binding.tvEmptyFavorite.visibility = View.GONE
        } else {
            binding.rvFavorites.visibility = View.GONE
            binding.tvEmptyFavorite.visibility = View.VISIBLE
        }
    }
}