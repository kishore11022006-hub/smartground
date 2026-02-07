package com.example.smartground

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminOwnerRequestsActivity : AppCompatActivity() {

    private val users = mutableListOf<UserModel>()
    private lateinit var adapter: OwnerRequestAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_owner_requests)

        val rv = findViewById<RecyclerView>(R.id.rvOwnerRequests)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = OwnerRequestAdapter(users,
            onApprove = { approveOwner(it) },
            onReject = { rejectOwner(it) }
        )

        rv.adapter = adapter

        loadRequests()
    }

    private fun loadRequests() {
        db.collection("users")
            .whereEqualTo("ownerRequest", "PENDING")
            .get()
            .addOnSuccessListener { docs ->
                users.clear()
                for (doc in docs) {
                    val user = doc.toObject(UserModel::class.java)
                        .copy(userId = doc.id)
                    users.add(user)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun approveOwner(user: UserModel) {
        db.collection("users").document(user.userId)
            .update(
                mapOf(
                    "role" to "OWNER",
                    "ownerRequest" to "APPROVED"
                )
            )
            .addOnSuccessListener {
                Toast.makeText(this, "Owner approved", Toast.LENGTH_SHORT).show()
                loadRequests()
            }
    }

    private fun rejectOwner(user: UserModel) {
        db.collection("users").document(user.userId)
            .update("ownerRequest", "REJECTED")
            .addOnSuccessListener {
                Toast.makeText(this, "Request rejected", Toast.LENGTH_SHORT).show()
                loadRequests()
            }
    }
}
