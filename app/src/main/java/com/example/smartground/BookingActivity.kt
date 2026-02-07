package com.example.smartground

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import java.util.*

class BookingActivity : AppCompatActivity() {

    private var selectedDate = ""
    private lateinit var selectedTime: String
    private lateinit var groundName: String
    private var price: Int = 0

    private val bookingRepo = BookingRepository()

    companion object {
        const val PAYMENT_REQUEST = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val tvGroundName = findViewById<TextView>(R.id.tvGroundName)
        val tvPrice = findViewById<TextView>(R.id.tvPrice)
        val btnSelectDate = findViewById<Button>(R.id.btnSelectDate)
        val spinnerTime = findViewById<Spinner>(R.id.spinnerTime)
        val btnConfirm = findViewById<Button>(R.id.btnConfirm)

        groundName = intent.getStringExtra("ground_name") ?: ""
        price = intent.getIntExtra("ground_price", 0)

        tvGroundName.text = groundName
        tvPrice.text = "₹$price / hour"

        val timeSlots = listOf(
            "6:00 AM - 7:00 AM",
            "7:00 AM - 8:00 AM",
            "8:00 AM - 9:00 AM",
            "5:00 PM - 6:00 PM",
            "6:00 PM - 7:00 PM"
        )

        spinnerTime.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            timeSlots
        )

        btnSelectDate.setOnClickListener {
            val cal = Calendar.getInstance()
            val picker = DatePickerDialog(
                this,
                { _, y, m, d ->
                    selectedDate = "$d/${m + 1}/$y"
                    btnSelectDate.text = selectedDate
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            picker.datePicker.minDate = System.currentTimeMillis()
            picker.show()
        }

        btnConfirm.setOnClickListener {
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Select date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            selectedTime = spinnerTime.selectedItem.toString()
            lockSlotAndProceed()
        }
    }

    private fun lockSlotAndProceed() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, "PLEASE LOGIN FIRST", Toast.LENGTH_LONG).show()
            return
        }

        val slotId = "${groundName}_${selectedDate}_${selectedTime}"

        bookingRepo.lockSlot(
            slotId = slotId,
            groundId = groundName,
            userId = user.uid,
            date = selectedDate,
            startTime = selectedTime,
            endTime = selectedTime,
            onSuccess = {
                val intent = Intent(this, PaymentActivity::class.java)
                intent.putExtra("amount", price)
                intent.putExtra("slotId", slotId)
                startActivityForResult(intent, PAYMENT_REQUEST)
            },
            onFailure = {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PAYMENT_REQUEST && resultCode == Activity.RESULT_OK) {
            confirmBooking()
        }
    }

    private fun confirmBooking() {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val slotId = "${groundName}_${selectedDate}_${selectedTime}"

        val booking = Booking(
            userId = user.uid,
            groundId = groundName,
            ownerId = "",
            slotId = slotId,
            amount = price,
            status = "CONFIRMED",
            createdAt = Timestamp.now()
        )

        bookingRepo.confirmBooking(
            slotId = slotId,
            booking = booking,
            onSuccess = {
                Toast.makeText(this, "Booking confirmed", Toast.LENGTH_LONG).show()
                finish()
            },
            onFailure = {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        )
    }
}
