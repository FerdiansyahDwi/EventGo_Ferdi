package com.example.eventgo

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.eventgo.databinding.ActivityProfileFragmentBinding
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private lateinit var binding: ActivityProfileFragmentBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = ActivityProfileFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = FirebaseAuth.getInstance().currentUser
        binding.tvName.text = user?.displayName ?: "Pengguna"
        binding.tvEmail.text = user?.email ?: "-"

        binding.btnLogout.setOnClickListener {
            // Logout
            FirebaseAuth.getInstance().signOut()
            SessionManager.clearSession()

            // Pindah ke Login
            val intent = Intent(requireContext(), MainActivity::class.java)
            // Bersihkan stack activity agar tidak bisa back
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}