package com.example.smartground

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class PaymentActivity : AppCompatActivity() {

    private val bookingRepo = BookingRepository()
    private lateinit var slotId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        val amount = intent.getIntExtra("amount", 0)
        slotId = intent.getStringExtra("slotId") ?: ""

        val tvAmount = findViewById<TextView>(R.id.tvAmount)
        val btnPay = findViewById<Button>(R.id.btnPay)
        val btnCancel = findViewById<Button>(R.id.btnCancel)

        tvAmount.text = "Amount to pay: ₹$amount"

        btnPay.setOnClickListener {
            setResult(Activity.RESULT_OK)
            finish()
        }

        btnCancel.setOnClickListener {
            unlockSlot()
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }

    private fun unlockSlot() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        if (slotId.isEmpty()) return
        bookingRepo.unlockSlot(slotId, user.uid)
    }
}
