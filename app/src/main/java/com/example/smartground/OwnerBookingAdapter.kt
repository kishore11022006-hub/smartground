package com.example.smartground

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OwnerBookingAdapter(
    private val bookings: List<BookingModel>
) : RecyclerView.Adapter<OwnerBookingAdapter.OwnerBookingViewHolder>() {

    class OwnerBookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvGround: TextView = view.findViewById(R.id.tvGround)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OwnerBookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_owner_booking, parent, false)
        return OwnerBookingViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: OwnerBookingViewHolder,
        position: Int
    ) {
        val booking = bookings[position]
        holder.tvGround.text = booking.groundId
        holder.tvAmount.text = "₹${booking.amount}"
        holder.tvStatus.text = booking.status
    }

    override fun getItemCount(): Int = bookings.size
}
