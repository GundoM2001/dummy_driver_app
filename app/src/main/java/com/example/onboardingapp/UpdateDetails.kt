package com.example.onboardingapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore

class UpdateDetails : AppCompatActivity() {
    private lateinit var backBtn: Button
    private lateinit var updateBtn: Button
    private lateinit var updateFirstName: EditText
    private lateinit var updateLastName: EditText
    private lateinit var updateEmail: EditText
    private lateinit var updateCellNo: EditText
    private lateinit var updateProgressBar: ProgressBar
    private var user: FirebaseUser? = null
    private lateinit var auth: FirebaseAuth
    private lateinit var fStore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_details)

        updateFirstName = findViewById(R.id.update_firstName)
        updateLastName = findViewById(R.id.update_lastName)
        updateCellNo = findViewById(R.id.update_phoneNo)
        updateEmail = findViewById(R.id.update_email)
        backBtn = findViewById(R.id.update_back_btn)
        updateBtn = findViewById(R.id.update_btn)
        updateProgressBar = findViewById(R.id.update_progressBar)
        fStore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        user = auth.currentUser

        backBtn.setOnClickListener {
            startActivity(Intent(this, Profile::class.java))
        }

        updateBtn.setOnClickListener {
            updateProgressBar.visibility = View.VISIBLE
            if (updateFirstName.text.toString().isEmpty() ||
                updateLastName.text.toString().isEmpty() ||
                updateCellNo.text.toString().isEmpty() ||
                updateEmail.text.toString().isEmpty()
            ) {
                Toast.makeText(this, "Please enter data on all fields", Toast.LENGTH_SHORT).show()
                updateProgressBar.visibility = View.GONE
                return@setOnClickListener
            }
            val email = updateEmail.text.toString()

            user?.updateEmail(email)?.addOnSuccessListener {
                updateProgressBar.visibility = View.GONE
                val documentReference = fStore.collection("users").document(user!!.uid)
                val edited = hashMapOf<String, Any>(
                    "email" to updateEmail.text.toString(),
                    "firstName" to updateFirstName.text.toString(),
                    "lastName" to updateLastName.text.toString(),
                    "cellNo" to updateCellNo.text.toString()
                )
                documentReference.update(edited).addOnSuccessListener {
                    Toast.makeText(this, "Details update successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(applicationContext, Profile::class.java))
                }.addOnFailureListener { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
                }
                Toast.makeText(this, "Email successfully changed", Toast.LENGTH_SHORT).show()
            }?.addOnFailureListener { e ->
                updateProgressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
