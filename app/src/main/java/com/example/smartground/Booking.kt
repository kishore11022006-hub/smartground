package com.example.smartground

import com.google.firebase.Timestamp

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val groundId: String = "",
    val ownerId: String = "",
    val slotId: String = "",
    val amount: Int = 0,
    val status: String = "",
    val createdAt: Timestamp? = null
)
