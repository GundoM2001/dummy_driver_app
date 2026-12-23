package com.example.onboardingapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class VerifyEmail : AppCompatActivity() {

    private lateinit var verifyBtn: Button
    private lateinit var auth: FirebaseAuth
    private var user: FirebaseUser? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_email)

        verifyBtn = findViewById(R.id.verification_btn)
        auth = FirebaseAuth.getInstance()
        user = auth.currentUser

        verifyBtn.setOnClickListener {
            if (user?.isEmailVerified == true) {
                Toast.makeText(applicationContext, "Email Verification successful", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, Dashboard::class.java))
            } else {
                Toast.makeText(applicationContext, "Email is still unverified", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
