package com.example.eventgo

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventgo.adapter.EventAdapter
import com.example.eventgo.databinding.ActivityEventListBinding
import com.example.eventgo.usecase.EventUseCase
import com.google.firebase.auth.FirebaseAuth

class EventListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventListBinding
    private lateinit var adapter: EventAdapter
    private val eventUseCase = EventUseCase()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // tombol back
        binding.toolbar.setNavigationOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        // Ambil User ID untuk fitur Favorit
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        // Setup Adapter dengan userId
        adapter = EventAdapter(this, mutableListOf(), userId)
        binding.rvEvents.layoutManager = LinearLayoutManager(this)
        binding.rvEvents.adapter = adapter

        // Load data awal
        loadEvents(null)

        // SETUP SWIPE REFRESH
        binding.swipeRefresh.setOnRefreshListener {
            // Reset search query saat refresh manual
            binding.searchView.setQuery("", false)
            binding.searchView.clearFocus()
            loadEvents(null)
        }

        // SETUP SEARCH
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                loadEvents(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    loadEvents(null)
                }
                return true
            }
        })
    }

    private fun loadEvents(query: String?) {
        // Tampilkan loading indikator
        binding.swipeRefresh.isRefreshing = true

        eventUseCase.getAllEvents(query) { events ->
            // Matikan loading setelah data didapat (atau gagal)
            binding.swipeRefresh.isRefreshing = false

            if (events.isNotEmpty()) {
                adapter.updateData(events)
                binding.tvEmpty.visibility = View.GONE
                binding.rvEvents.visibility = View.VISIBLE
            } else {
                adapter.updateData(emptyList())
                binding.tvEmpty.text = if (query != null) "Event '$query' tidak ditemukan" else "Belum ada event."
                binding.tvEmpty.visibility = View.VISIBLE
                binding.rvEvents.visibility = View.GONE
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 200 && resultCode == RESULT_OK) {
            loadEvents(null)
        }
    }
}