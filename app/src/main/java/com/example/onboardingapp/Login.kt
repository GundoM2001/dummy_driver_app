package com.example.onboardingapp

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class Login : AppCompatActivity() {

    private lateinit var goToRegisterBtn: Button
    private lateinit var loginBtn: Button
    private lateinit var loginEmail: TextInputEditText
    private lateinit var loginPassword: TextInputEditText
    private lateinit var loginProgressBar: ProgressBar
    private lateinit var resetBtn: TextView
    private lateinit var auth: FirebaseAuth

    override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val i = Intent(applicationContext, Dashboard::class.java)
            startActivity(i)
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        loginBtn = findViewById(R.id.login_btn)
        loginEmail = findViewById(R.id.login_email)
        loginPassword = findViewById(R.id.login_password)
        loginProgressBar = findViewById(R.id.login_progeressBar)
        goToRegisterBtn = findViewById(R.id.goToRegister_btn)
        resetBtn = findViewById(R.id.reset_password_btn)
        auth = FirebaseAuth.getInstance()

        loginBtn.setOnClickListener {
            loginProgressBar.visibility = View.VISIBLE
            val email = loginEmail.text.toString().trim()
            val password = loginPassword.text.toString().trim()

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Please enter your email address", Toast.LENGTH_SHORT).show()
                loginProgressBar.visibility = View.GONE
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show()
                loginProgressBar.visibility = View.GONE
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Succeeded.", Toast.LENGTH_SHORT).show()
                        loginProgressBar.visibility = View.GONE

                        val i = Intent(applicationContext, Dashboard::class.java)
                        startActivity(i)
                        finish()
                    } else {
                        Toast.makeText(this, "Login failed.", Toast.LENGTH_SHORT).show()
                        val i2 = Intent(applicationContext, Login::class.java)
                        loginProgressBar.visibility = View.GONE
                        startActivity(i2)
                        finish()
                    }
                }
        }

        resetBtn.setOnClickListener { v ->
            val resetMail = EditText(v.context)
            val passwordResetDialog = AlertDialog.Builder(v.context)
            passwordResetDialog.setTitle("Reset Password")
            passwordResetDialog.setMessage("Enter your email address to receive the reset link")
            passwordResetDialog.setView(resetMail)

            passwordResetDialog.setPositiveButton("Reset password") { _, _ ->
                val mail = resetMail.text.toString()
                auth.sendPasswordResetEmail(mail).addOnSuccessListener {
                    Toast.makeText(this, "Link sent to your email", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener { e ->
                    Toast.makeText(this, "Error! Reset link not sent ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            passwordResetDialog.setNegativeButton("Never mind") { dialog, _ ->
                dialog.dismiss()
            }
            passwordResetDialog.create().show()
        }

        goToRegisterBtn.setOnClickListener {
            val i = Intent(this, Register::class.java)
            startActivity(i)
        }
    }
}
