package com.example.onboardingapp

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Register : AppCompatActivity() {

    private lateinit var goToLoginBtn: Button
    private lateinit var registerBtn: Button
    private lateinit var registerFirstName: TextInputEditText
    private lateinit var registerLastName: TextInputEditText
    private lateinit var registerCellNo: TextInputEditText
    private lateinit var registerEmail: TextInputEditText
    private lateinit var registerPassword: TextInputEditText
    private lateinit var registerConfirmPassword: TextInputEditText
    private lateinit var auth: FirebaseAuth
    private lateinit var fstore: FirebaseFirestore
    private var userId: String? = null
    private lateinit var regProgressBar: ProgressBar

    companion object {
        private const val TAG = "Register"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        fstore = FirebaseFirestore.getInstance()

        registerFirstName = findViewById(R.id.register_firstName)
        registerLastName = findViewById(R.id.register_lastName)
        registerCellNo = findViewById(R.id.register_phoneNo)
        registerEmail = findViewById(R.id.register_email)
        registerPassword = findViewById(R.id.register_password)
        registerConfirmPassword = findViewById(R.id.confirm_password)
        goToLoginBtn = findViewById(R.id.goToLogin_btn)
        registerBtn = findViewById(R.id.register_btn)
        regProgressBar = findViewById(R.id.reg_progeressBar)

        registerBtn.setOnClickListener {
            regProgressBar.visibility = View.VISIBLE
            val firstName = registerFirstName.text.toString()
            val lastName = registerLastName.text.toString()
            val cellNo = registerCellNo.text.toString()
            val email = registerEmail.text.toString()
            val password = registerPassword.text.toString()
            val confirmPassword = registerConfirmPassword.text.toString()

            if (!isEmailValid(email)) {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_LONG).show()
                regProgressBar.visibility = View.GONE
                return@setOnClickListener
            }

            if (!isValidPassword(password)) {
                Toast.makeText(this, "Invalid password", Toast.LENGTH_LONG).show()
                regProgressBar.visibility = View.GONE
                return@setOnClickListener
            }

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Please enter your email address", Toast.LENGTH_SHORT).show()
                regProgressBar.visibility = View.GONE
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please choose your password", Toast.LENGTH_SHORT).show()
                regProgressBar.visibility = View.GONE
                return@setOnClickListener
            }
            if (TextUtils.isEmpty(confirmPassword)) {
                Toast.makeText(this, "Please confirm your password", Toast.LENGTH_SHORT).show()
                regProgressBar.visibility = View.GONE
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                Toast.makeText(this, "The two passwords do not match", Toast.LENGTH_SHORT).show()
                regProgressBar.visibility = View.GONE
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val fuser = auth.currentUser
                        fuser?.sendEmailVerification()?.addOnSuccessListener {
                            Toast.makeText(applicationContext, "Please click the link on the verification email", Toast.LENGTH_LONG).show()
                        }?.addOnFailureListener { e ->
                            Log.d(TAG, "Error: ${e.message}")
                        }

                        Log.d(TAG, "createUserWithEmail:success")
                        regProgressBar.visibility = View.GONE
                        Toast.makeText(this, "Registration Complete", Toast.LENGTH_SHORT).show()
                        userId = auth.currentUser?.uid
                        val documentReference = fstore.document("users/$userId")
                        val userMap = hashMapOf<String, Any>(
                            "firstName" to firstName,
                            "lastName" to lastName,
                            "cellNo" to cellNo,
                            "email" to email
                        )
                        documentReference.set(userMap).addOnSuccessListener {
                            val i = Intent(applicationContext, Dashboard::class.java)
                            startActivity(i)
                            Log.d(TAG, "Your Account has been created$userId")
                        }.addOnFailureListener { e ->
                            Log.e("TAG_1", "Error adding document", e)
                        }
                    } else {
                        Log.w(TAG, "createUserWithEmail:failure", task.exception)
                        Toast.makeText(this, "Registration failed.", Toast.LENGTH_SHORT).show()
                        regProgressBar.visibility = View.GONE
                    }
                }
        }

        goToLoginBtn.setOnClickListener {
            val i = Intent(this, Login::class.java)
            startActivity(i)
        }
    }

    private fun isEmailValid(email: String): Boolean {
        val emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        return email.matches(emailPattern.toRegex())
    }

    private fun isValidPassword(password: String): Boolean {
        val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$"
        return password.matches(passwordPattern.toRegex())
    }
}
