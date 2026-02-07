package com.example.smartground

data class Ground(
    val name: String,
    val city: String,
    val pricePerHour: Int,
    val latitude: Double,
    val longitude: Double,
    val isAvailable: Boolean,
    var distanceKm: Double = 0.0
)
