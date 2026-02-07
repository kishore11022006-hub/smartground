package com.example.smartground

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RequestOwnerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_owner)

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val btnRequest = findViewById<Button>(R.id.btnRequest)

        val user = FirebaseAuth.getInstance().currentUser ?: return
        val userRef = FirebaseFirestore.getInstance()
            .collection("users")
            .document(user.uid)

        userRef.get().addOnSuccessListener { doc ->
            val status = doc.getString("ownerRequest") ?: "NONE"

            when (status) {
                "NONE" -> {
                    tvStatus.text = "You are currently a normal user."
                    btnRequest.isEnabled = true
                }
                "PENDING" -> {
                    tvStatus.text = "Your owner request is under review."
                    btnRequest.isEnabled = false
                }
                "APPROVED" -> {
                    tvStatus.text = "You are already an owner."
                    btnRequest.isEnabled = false
                }
                "REJECTED" -> {
                    tvStatus.text = "Your previous request was rejected."
                    btnRequest.isEnabled = true
                }
            }
        }

        btnRequest.setOnClickListener {
            userRef.update("ownerRequest", "PENDING")
                .addOnSuccessListener {
                    Toast.makeText(this, "Request sent to admin", Toast.LENGTH_SHORT).show()
                    btnRequest.isEnabled = false
                    tvStatus.text = "Your owner request is under review."
                }
        }
    }
}
