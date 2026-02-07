package com.example.smartground

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class GroundAdapter(
    private val groundList: List<Ground>
) : RecyclerView.Adapter<GroundAdapter.GroundViewHolder>() {

    class GroundViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGroundName: TextView = itemView.findViewById(R.id.tvGroundName)
        val tvCity: TextView = itemView.findViewById(R.id.tvCity)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroundViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ground, parent, false)
        return GroundViewHolder(view)
    }

    override fun onBindViewHolder(holder: GroundViewHolder, position: Int) {
        val ground = groundList[position]

        holder.tvGroundName.text = ground.name
        holder.tvCity.text = "City: ${ground.city}"
        holder.tvPrice.text = "₹${ground.pricePerHour} / hour"
        holder.tvDistance.text = String.format(
            Locale.getDefault(),
            "Distance: %.2f km",
            ground.distanceKm
        )

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, BookingActivity::class.java)
            intent.putExtra("ground_name", ground.name)
            intent.putExtra("ground_price", ground.pricePerHour)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = groundList.size
}
