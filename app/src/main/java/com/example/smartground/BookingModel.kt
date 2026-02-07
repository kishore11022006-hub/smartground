package com.example.smartground

data class BookingModel(
    val bookingId: String = "",
    val groundId: String = "",
    val amount: Int = 0,
    val status: String = "",
    val userId: String = "",
    val ownerId: String = ""
)
