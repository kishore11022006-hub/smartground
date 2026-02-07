package com.example.smartground

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminBookingsActivity : AppCompatActivity() {

    private val bookingList = mutableListOf<Booking>()
    private lateinit var adapter: BookingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_bookings)

        val recyclerView = findViewById<RecyclerView>(R.id.rvAdminBookings)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // ✅ Admin does NOT cancel bookings → empty lambda
        adapter = BookingAdapter(bookingList) { /* NO-OP */ }

        recyclerView.adapter = adapter

        loadAllBookings()
    }

    private fun loadAllBookings() {
        FirebaseFirestore.getInstance()
            .collection("bookings")
            .get()
            .addOnSuccessListener { docs ->
                bookingList.clear()

                for (doc in docs) {
                    val booking = doc.toObject(Booking::class.java)
                        .copy(bookingId = doc.id)
                    bookingList.add(booking)
                }

                bookingList.sortByDescending { it.createdAt }
                adapter.notifyDataSetChanged()
            }
    }
}
