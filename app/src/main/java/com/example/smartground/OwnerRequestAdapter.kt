package com.example.smartground

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OwnerRequestAdapter(
    private val users: List<UserModel>,
    private val onApprove: (UserModel) -> Unit,
    private val onReject: (UserModel) -> Unit
) : RecyclerView.Adapter<OwnerRequestAdapter.OwnerViewHolder>() {

    inner class OwnerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPhone: TextView = view.findViewById(R.id.tvPhone)
        val btnApprove: Button = view.findViewById(R.id.btnApprove)
        val btnReject: Button = view.findViewById(R.id.btnReject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OwnerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_owner_request, parent, false)
        return OwnerViewHolder(view)
    }

    override fun onBindViewHolder(holder: OwnerViewHolder, position: Int) {
        val user = users[position]

        holder.tvName.text = user.name.ifEmpty { "Unnamed User" }
        holder.tvPhone.text = user.phone

        holder.btnApprove.setOnClickListener { onApprove(user) }
        holder.btnReject.setOnClickListener { onReject(user) }
    }

    override fun getItemCount(): Int = users.size
}
