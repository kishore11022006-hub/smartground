package com.example.smartground

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class OwnerDashboardActivity : AppCompatActivity() {

    private lateinit var tvTotalEarnings: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: OwnerBookingAdapter

    private val bookingList = mutableListOf<BookingModel>()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_dashboard)

        tvTotalEarnings = findViewById(R.id.tvTotalEarnings)
        recyclerView = findViewById(R.id.rvOwnerBookings)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = OwnerBookingAdapter(bookingList)
        recyclerView.adapter = adapter

        loadOwnerBookings()
    }

    private fun loadOwnerBookings() {
        val ownerId = auth.currentUser?.uid ?: return

        db.collection("bookings")
            .whereEqualTo("ownerId", ownerId)
            .get()
            .addOnSuccessListener { documents ->
                bookingList.clear()
                var total = 0

                for (doc in documents) {
                    val booking = doc.toObject(BookingModel::class.java)
                    bookingList.add(booking)

                    if (booking.status == "CONFIRMED") {
                        total += booking.amount
                    }
                }

                tvTotalEarnings.text = "Total Earnings: ₹$total"
                adapter.notifyDataSetChanged()
            }
    }
}
