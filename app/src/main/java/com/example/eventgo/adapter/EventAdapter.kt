package com.example.eventgo.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.eventgo.EditEventActivity
import com.example.eventgo.EventDetailActivity
import com.example.eventgo.R
import com.example.eventgo.entity.Event
import com.example.eventgo.usecase.EventUseCase
import com.example.eventgo.SessionManager
import com.example.eventgo.api.RetrofitClient
import com.example.eventgo.entity.SingleEventResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class EventAdapter(
    private val context: Context,
    private var eventList: MutableList<Event>,
    private val currentUserId: String?,
    private val onRemoveItem: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    private val eventUseCase = EventUseCase()

    inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivEvent: ImageView = itemView.findViewById(R.id.ivEvent)
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val btnDetail: Button = itemView.findViewById(R.id.btnDetail)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
        val btnFavorite: ImageButton = itemView.findViewById(R.id.btnFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun getItemCount(): Int = eventList.size

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = eventList[position]

        holder.tvTitle.text = event.title
        holder.tvLocation.text = "Lokasi: ${event.location}"
        holder.tvDate.text = "Tanggal: ${event.date}"
        val priceAsLong = event.price.toLong()
        val formattedPrice = String.format(Locale("in", "ID"), "%,d", priceAsLong)
        holder.tvPrice.text = "Harga: Rp${formattedPrice}"

        val userRole = SessionManager.getUserRole()

        if (userRole == "admin") {
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnDetail.visibility = View.VISIBLE
            holder.btnFavorite.visibility = View.GONE
        } else {
             holder.btnEdit.visibility = View.GONE
            holder.btnDelete.visibility = View.GONE
            holder.btnDetail.visibility = View.VISIBLE
            holder.btnFavorite.visibility = View.VISIBLE
        }

        Glide.with(context)
            .load(event.imageUrl)
            .placeholder(R.drawable.ic_image_placeholder)
            .into(holder.ivEvent)

        // Tombol DETAIL
        holder.btnDetail.setOnClickListener {
            val intent = Intent(context, EventDetailActivity::class.java)
            intent.putExtra("event_id", event.id.toString())
            context.startActivity(intent)
        }

        // Tombol EDIT
        holder.btnEdit.setOnClickListener {
            val intent = Intent(context, EditEventActivity::class.java)
            intent.putExtra("event_id", event.id.toString())

            if (context is AppCompatActivity) {
                context.startActivityForResult(intent, 200)
            }
        }

        // Tombol DELETE
        holder.btnDelete.setOnClickListener {
            event.id?.let { eventId ->
                eventUseCase.deleteEvent(eventId.toString(), {
                    Toast.makeText(context, "Event berhasil dihapus", Toast.LENGTH_SHORT).show()
                    val newList = eventList.toMutableList()
                    newList.removeAt(position)
                    updateData(newList)
                }, {
                    Toast.makeText(context, "Gagal menghapus event: ${it.message}", Toast.LENGTH_SHORT).show()
                })
            }
        }

        if (event.isFavorited) {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_red)
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
        }

        // Logika Klik Favorit
        holder.btnFavorite.setOnClickListener {
            if (currentUserId == null) {
                Toast.makeText(context, "Login dulu bos!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            RetrofitClient.instance.toggleFavorite(currentUserId, event.id.toString())
                .enqueue(object : Callback<SingleEventResponse> {
                    override fun onResponse(call: Call<SingleEventResponse>, response: Response<SingleEventResponse>) {
                        if (response.isSuccessful) {
                            val resp = response.body()
                            Toast.makeText(context, resp?.message, Toast.LENGTH_SHORT).show()

                            if (resp?.isFavorited == true) {
                                holder.btnFavorite.setImageResource(R.drawable.ic_favorite_red)
                                event.isFavorited = true
                            } else {
                                holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border)
                                event.isFavorited = false

                                onRemoveItem?.invoke(holder.adapterPosition)
                            }
                        }
                    }
                    override fun onFailure(call: Call<SingleEventResponse>, t: Throwable) {
                        Toast.makeText(context, "Gagal koneksi", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    fun updateData(newList: List<Event>) {
        eventList = newList.toMutableList()
        notifyDataSetChanged()
    }

    fun removeItem(position: Int) {
        if (position >= 0 && position < eventList.size) {
            eventList.removeAt(position)
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, eventList.size)
        }
    }

    fun updateSingleItem(updatedEvent: Event) {
        val index = eventList.indexOfFirst { it.id == updatedEvent.id }
        if (index != -1) {
            eventList[index] = updatedEvent
            notifyItemChanged(index)
        }
    }
}