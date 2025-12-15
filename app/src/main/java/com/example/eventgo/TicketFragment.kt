package com.example.eventgo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventgo.adapter.OrderAdapter
import com.example.eventgo.databinding.ActivityTicketFragmentBinding
import com.example.eventgo.usecase.OrderUseCase
import com.google.firebase.auth.FirebaseAuth

class TicketFragment : Fragment() {

    private lateinit var binding: ActivityTicketFragmentBinding
    private lateinit var adapter: OrderAdapter
    private val orderUseCase = OrderUseCase()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = ActivityTicketFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        adapter = OrderAdapter(requireContext(), listOf())
        binding.rvMyTickets.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyTickets.adapter = adapter

        loadTickets(userId)
    }

    private fun loadTickets(userId: String) {
        orderUseCase.getOrdersForUser(userId) { orders ->
            if (orders.isNotEmpty()) {
                adapter.updateData(orders)
                binding.tvEmptyTickets.visibility = View.GONE
            } else {
                binding.tvEmptyTickets.visibility = View.VISIBLE
            }
        }
    }
}