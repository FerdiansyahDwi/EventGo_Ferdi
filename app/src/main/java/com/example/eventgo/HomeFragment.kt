package com.example.eventgo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventgo.adapter.EventAdapter
import com.example.eventgo.databinding.ActivityHomeFragmentBinding
import com.example.eventgo.usecase.EventUseCase
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private lateinit var binding: ActivityHomeFragmentBinding
    private lateinit var adapter: EventAdapter
    private val eventUseCase = EventUseCase()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = ActivityHomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup Adapter
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        adapter = EventAdapter(requireContext(), mutableListOf(), userId, null)

        binding.rvEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEvents.adapter = adapter

        // Load Data Awal
        loadEvents(null, userId)

        // Swipe Refresh
        binding.swipeRefresh.setOnRefreshListener {
            binding.searchView.setQuery("", false)
            binding.searchView.clearFocus()
            loadEvents(null, userId)
        }

        // Search View
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                loadEvents(query, userId)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    loadEvents(null, userId)
                }
                return true
            }
        })
    }

    private fun loadEvents(query: String?, userId: String?) {
        binding.swipeRefresh.isRefreshing = true

        eventUseCase.getAllEvents(query, userId) { events ->
            binding.swipeRefresh.isRefreshing = false

            if (events.isNotEmpty()) {
                adapter.updateData(events)
                binding.tvEmpty.visibility = View.GONE
                binding.rvEvents.visibility = View.VISIBLE
            } else {
                adapter.updateData(emptyList())
                binding.tvEmpty.text = "Tidak ada event ditemukan"
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvEvents.visibility = View.GONE
            }
        }
    }
}