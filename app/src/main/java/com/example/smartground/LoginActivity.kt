package com.example.smartground

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // Email views
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnEmailLogin = findViewById<Button>(R.id.btnEmailLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        // Phone views
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etOtp = findViewById<EditText>(R.id.etOtp)
        val btnSendOtp = findViewById<Button>(R.id.btnSendOtp)
        val btnVerify = findViewById<Button>(R.id.btnVerify)

        // 🔹 EMAIL LOGIN
        btnEmailLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                toast("Email & Password required")
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    goToMain()
                }
                .addOnFailureListener {
                    toast(it.message ?: "Login failed")
                }
        }

        // 🔹 EMAIL REGISTER
        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.length < 6) {
                toast("Valid email & 6+ char password required")
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    goToMain()
                }
                .addOnFailureListener {
                    toast(it.message ?: "Registration failed")
                }
        }

        // 🔹 PHONE OTP
        btnSendOtp.setOnClickListener {
            val phone = "+91" + etPhone.text.toString().trim()
            sendOtp(phone, etOtp, btnVerify)
        }

        btnVerify.setOnClickListener {
            verifyOtp(etOtp.text.toString().trim())
        }
    }

    private fun sendOtp(phone: String, etOtp: EditText, btnVerify: Button) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                toast(e.message ?: "OTP failed")
            }

            override fun onCodeSent(
                id: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                verificationId = id
                etOtp.visibility = EditText.VISIBLE
                btnVerify.visibility = Button.VISIBLE
            }
        }

        PhoneAuthProvider.getInstance().verifyPhoneNumber(
            phone,
            60,
            TimeUnit.SECONDS,
            this,
            callbacks
        )
    }

    private fun verifyOtp(code: String) {
        val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
        signInWithCredential(credential)
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener { goToMain() }
            .addOnFailureListener { toast("OTP verification failed") }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
