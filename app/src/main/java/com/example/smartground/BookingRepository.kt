package com.example.smartground

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class BookingRepository {

    private val db = FirebaseFirestore.getInstance()

    // 🔒 Lock slot
    fun lockSlot(
        slotId: String,
        groundId: String,
        userId: String,
        date: String,
        startTime: String,
        endTime: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val slotRef = db.collection("slots").document(slotId)

        db.runTransaction { transaction ->
            val snap = transaction.get(slotRef)
            val now = System.currentTimeMillis()
            val expiry = 5 * 60 * 1000

            if (snap.exists()) {
                val status = snap.getString("status")
                val lockedAt = snap.getTimestamp("lockedAt")?.toDate()?.time ?: 0L
                if (status == "locked" && now - lockedAt < expiry) {
                    throw Exception("Slot already locked")
                }
            }

            val slotData = hashMapOf(
                "groundId" to groundId,
                "date" to date,
                "startTime" to startTime,
                "endTime" to endTime,
                "status" to "locked",
                "lockedBy" to userId,
                "lockedAt" to Timestamp.now()
            )

            transaction.set(slotRef, slotData, SetOptions.merge())
        }.addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it.message ?: "Lock failed") }
    }

    // ✅ Confirm booking
    fun confirmBooking(
        slotId: String,
        booking: Booking,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val slotRef = db.collection("slots").document(slotId)
        val bookingRef = db.collection("bookings").document()

        db.runTransaction { transaction ->
            transaction.update(slotRef, "status", "booked")
            transaction.set(bookingRef, booking)
        }.addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it.message ?: "Booking failed") }
    }

    // ❌ Cancel booking after confirmation
    fun cancelBooking(
        bookingId: String,
        slotId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val bookingRef = db.collection("bookings").document(bookingId)
        val slotRef = db.collection("slots").document(slotId)

        db.runTransaction { transaction ->
            transaction.update(bookingRef, "status", "CANCELLED")
            transaction.update(
                slotRef,
                mapOf(
                    "status" to "available",
                    "lockedBy" to null,
                    "lockedAt" to null
                )
            )
        }.addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it.message ?: "Cancel failed") }
    }

    // 🔓 Unlock slot (payment cancelled)
    fun unlockSlot(slotId: String, userId: String) {
        val slotRef = db.collection("slots").document(slotId)

        db.runTransaction { transaction ->
            val snap = transaction.get(slotRef)
            if (!snap.exists()) return@runTransaction
            if (snap.getString("lockedBy") == userId) {
                transaction.update(
                    slotRef,
                    mapOf(
                        "status" to "available",
                        "lockedBy" to null,
                        "lockedAt" to null
                    )
                )
            }
        }
    }
}
