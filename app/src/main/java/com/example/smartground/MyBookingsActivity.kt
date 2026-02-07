package com.example.smartground

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyBookingsActivity : AppCompatActivity() {

    private val bookings = mutableListOf<Booking>()
    private lateinit var adapter: BookingAdapter
    private val repo = BookingRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bookings)

        val rv = findViewById<RecyclerView>(R.id.rvBookings)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = BookingAdapter(bookings) { booking ->
            cancelBooking(booking)
        }
        rv.adapter = adapter

        loadBookings()
    }

    private fun loadBookings() {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        FirebaseFirestore.getInstance()
            .collection("bookings")
            .whereEqualTo("userId", user.uid)
            .get()
            .addOnSuccessListener { docs ->
                bookings.clear()
                for (doc in docs) {
                    val booking = doc.toObject(Booking::class.java)
                        .copy(bookingId = doc.id)
                    bookings.add(booking)
                }
                bookings.sortByDescending { it.createdAt }
                adapter.notifyDataSetChanged()
            }
    }

    private fun cancelBooking(booking: Booking) {
        repo.cancelBooking(
            bookingId = booking.bookingId,
            slotId = booking.slotId,
            onSuccess = {
                Toast.makeText(this, "Booking cancelled", Toast.LENGTH_SHORT).show()
                loadBookings()
            },
            onFailure = {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        )
    }
}
