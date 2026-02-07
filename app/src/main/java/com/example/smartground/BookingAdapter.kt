package com.example.smartground

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BookingAdapter(
    private val bookings: List<Booking>,
    private val onCancel: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    inner class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvGround: TextView = view.findViewById(R.id.tvGround)
        val tvDateTime: TextView = view.findViewById(R.id.tvDateTime)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnCancel: Button = view.findViewById(R.id.btnCancel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]

        holder.tvGround.text = booking.groundId
        holder.tvDateTime.text = booking.slotId
        holder.tvPrice.text = "₹${booking.amount}"
        holder.tvStatus.text = booking.status

        when (booking.status) {
            "CONFIRMED" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#16A34A")) // green
                holder.btnCancel.visibility = View.VISIBLE
                holder.btnCancel.setOnClickListener { onCancel(booking) }
            }

            "CANCELLED" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#DC2626")) // red
                holder.btnCancel.visibility = View.GONE
            }

            else -> {
                holder.tvStatus.setTextColor(Color.parseColor("#6B7280"))
                holder.btnCancel.visibility = View.GONE
            }
        }
    }

    override fun getItemCount() = bookings.size
}
