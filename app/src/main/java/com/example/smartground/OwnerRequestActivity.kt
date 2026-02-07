package com.example.smartground

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class OwnerRequestActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: OwnerRequestAdapter
    private val userList = mutableListOf<UserModel>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_request)

        recyclerView = findViewById(R.id.rvOwnerRequests)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = OwnerRequestAdapter(
            userList,
            onApprove = { user -> approveOwner(user) },
            onReject = { user -> rejectOwner(user) }
        )

        recyclerView.adapter = adapter

        loadOwnerRequests()
    }

    private fun loadOwnerRequests() {
        db.collection("users")
            .whereEqualTo("ownerRequest", "PENDING")
            .get()
            .addOnSuccessListener { documents ->
                userList.clear()

                for (doc in documents) {
                    val user = UserModel(
                        userId = doc.id, // ✅ SOURCE OF TRUTH
                        name = doc.getString("name") ?: "Unknown",
                        phone = doc.getString("phone") ?: "",
                        role = doc.getString("role") ?: "USER",
                        ownerRequest = doc.getString("ownerRequest") ?: "NONE"
                    )
                    userList.add(user)
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load requests", Toast.LENGTH_SHORT).show()
            }
    }



    private fun approveOwner(user: UserModel) {
        db.collection("users")
            .document(user.userId)
            .update(
                mapOf(
                    "role" to "OWNER",
                    "ownerRequest" to "APPROVED"
                )
            )
            .addOnSuccessListener {
                Toast.makeText(this, "Approved", Toast.LENGTH_SHORT).show()
                loadOwnerRequests()
            }
    }

    private fun rejectOwner(user: UserModel) {
        db.collection("users")
            .document(user.userId)
            .update("ownerRequest", "REJECTED")
            .addOnSuccessListener {
                Toast.makeText(this, "Rejected", Toast.LENGTH_SHORT).show()
                loadOwnerRequests()
            }
    }
}
