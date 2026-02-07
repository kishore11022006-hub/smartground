
package com.example.smartground

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private val LOCATION_PERMISSION_REQUEST = 1001
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var adapter: GroundAdapter

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // ✅ Ground list (USER SIDE)
    private val grounds = mutableListOf(
        Ground("HAL Football Ground", "Bengaluru", 800, 12.9550, 77.6682, true),
        Ground("Indiranagar Turf", "Bengaluru", 1200, 12.9719, 77.6412, false),
        Ground("Nellore Sports Arena", "Nellore", 700, 14.4426, 79.9865, true),
        Ground("Delhi NCR Sports Complex", "Delhi", 1500, 28.6139, 77.2090, true)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 If not logged in → Login
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 🔍 CHECK ROLE FIRST
        db.collection("users")
            .document(currentUser.uid)
            .get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role") ?: "USER"

                if (role == "OWNER") {
                    // 👉 OWNER goes to dashboard
                    startActivity(Intent(this, OwnerDashboardActivity::class.java))
                    finish()
                } else {
                    // 👉 USER stays on home
                    setupUserHome()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load user role", Toast.LENGTH_SHORT).show()
                setupUserHome()
            }
    }

    // 🏠 USER HOME SETUP
    private fun setupUserHome() {
        setContentView(R.layout.activity_main)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rvGrounds)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GroundAdapter(grounds)
        recyclerView.adapter = adapter

        // 🔓 Logout
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // 📖 My Bookings
        findViewById<Button>(R.id.btnMyBookings).setOnClickListener {
            startActivity(Intent(this, MyBookingsActivity::class.java))
        }

        checkLocationPermission()
    }

    // 📍 Location permission
    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        } else {
            fetchLocation()
        }
    }

    // 📍 Fetch location
    private fun fetchLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->

                if (location == null) {
                    Toast.makeText(
                        this,
                        "Turn on GPS for distance calculation",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@addOnSuccessListener
                }

                val userLat = location.latitude
                val userLon = location.longitude

                grounds.forEach { ground ->
                    ground.distanceKm = DistanceUtil.distanceInKm(
                        userLat,
                        userLon,
                        ground.latitude,
                        ground.longitude
                    )
                }

                grounds.sortBy { it.distanceKm }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Unable to fetch location", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation()
        }
    }
}
