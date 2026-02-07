package com.example.smartground

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.*

class GroundsListActivity : AppCompatActivity() {

    private lateinit var adapter: GroundAdapter
    private lateinit var locationHelper: LocationHelper

    private val allGrounds = mutableListOf<Ground>()
    private val nearbyGrounds = mutableListOf<Ground>()

    private var lastKnownLocation: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_grounds_list)

        val recyclerView = findViewById<RecyclerView>(R.id.rvGrounds)
        val btnRefresh = findViewById<Button>(R.id.btnRefresh)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GroundAdapter(nearbyGrounds)
        recyclerView.adapter = adapter

        locationHelper = LocationHelper(this)

        loadAllGrounds()
        requestLocationPermission()

        btnRefresh.setOnClickListener {
            lastKnownLocation?.let {
                updateNearbyGrounds(it)
            } ?: Toast.makeText(
                this,
                "Waiting for location...",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // 🔹 Static grounds (from DB later)
    private fun loadAllGrounds() {
        allGrounds.clear()

        allGrounds.add(Ground("HAL Football Ground", "Bangalore", 500, 12.9562, 77.7019, true))
        allGrounds.add(Ground("Indiranagar Turf", "Bangalore", 800, 12.9784, 77.6408, true))
        allGrounds.add(Ground("Kanteerava Stadium", "Bangalore", 1000, 12.9344, 77.5821, true))
        allGrounds.add(Ground("Yelahanka Sports Arena", "Bangalore", 700, 13.1007, 77.5963, true))
        allGrounds.add(Ground("Whitefield Turf", "Bangalore", 900, 12.9698, 77.7499, true))
        allGrounds.add(Ground("Electronic City Ground", "Bangalore", 600, 12.8390, 77.6770, true))
        allGrounds.add(Ground("JP Nagar Sports Hub", "Bangalore", 650, 12.9077, 77.5855, true))
        allGrounds.add(Ground("BTM Sports Arena", "Bangalore", 550, 12.9166, 77.6101, true))
        allGrounds.add(Ground("KR Puram Turf", "Bangalore", 750, 13.0077, 77.6955, true))
        allGrounds.add(Ground("Hebbal Sports Complex", "Bangalore", 850, 13.0358, 77.5970, true))
        allGrounds.add(Ground("Sarjapur Turf", "Bangalore", 950, 12.8615, 77.7860, true))
    }

    private fun requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                200
            )
        } else {
            startLiveLocation()
        }
    }

    private fun startLiveLocation() {
        locationHelper.startLocationUpdates { location ->
            lastKnownLocation = location
            updateNearbyGrounds(location)
        }
    }

    // ⭐ CORE LOGIC: nearest 10 only
    private fun updateNearbyGrounds(userLocation: Location) {
        for (ground in allGrounds) {
            ground.distanceKm = calculateDistance(
                userLocation.latitude,
                userLocation.longitude,
                ground.latitude,
                ground.longitude
            )
        }

        nearbyGrounds.clear()
        nearbyGrounds.addAll(
            allGrounds
                .sortedBy { it.distanceKm }
                .take(10) // 🔥 ONLY TOP 10
        )

        adapter.notifyDataSetChanged()
    }

    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    override fun onDestroy() {
        super.onDestroy()
        locationHelper.stopLocationUpdates()
    }
}
