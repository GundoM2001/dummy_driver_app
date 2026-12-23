package com.example.onboardingapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.squareup.picasso.Picasso

class Profile : AppCompatActivity() {
    private lateinit var firstName: TextView
    private lateinit var lastName: TextView
    private lateinit var cellNo: TextView
    private lateinit var email: TextView
    private lateinit var updateBtn: TextView
    private lateinit var logoutBtn: TextView
    private lateinit var deleteBtn: TextView
    private lateinit var uploadPicturebtn: TextView
    private lateinit var profilePicture: ImageView
    private lateinit var auth: FirebaseAuth
    private lateinit var backBtn: Button
    private var user: FirebaseUser? = null
    private lateinit var fStore: FirebaseFirestore
    private lateinit var storageReference: StorageReference
    private lateinit var uid: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        firstName = findViewById(R.id.disp_firstName)
        lastName = findViewById(R.id.disp_lastName)
        cellNo = findViewById(R.id.disp_cellNo)
        email = findViewById(R.id.disp_email)
        logoutBtn = findViewById(R.id.logout_button)
        backBtn = findViewById(R.id.back_btn)
        profilePicture = findViewById(R.id.profile_picture)
        uploadPicturebtn = findViewById(R.id.updload_profile_pic_btn)
        updateBtn = findViewById(R.id.update_details_btn)
        deleteBtn = findViewById(R.id.delete_button)

        auth = FirebaseAuth.getInstance()
        fStore = FirebaseFirestore.getInstance()
        storageReference = FirebaseStorage.getInstance().reference

        val currentUser = auth.currentUser
        if (currentUser == null) {
            val i = Intent(applicationContext, Login::class.java)
            startActivity(i)
            finish()
            return
        }

        uid = currentUser.uid
        user = currentUser

        val profileRef = storageReference.child("users/$uid/profile.jpg")
        profileRef.downloadUrl.addOnSuccessListener { uri ->
            Picasso.get().load(uri).into(profilePicture)
        }

        val documentReference = fStore.collection("users").document(uid)
        documentReference.addSnapshotListener(this) { value, _ ->
            if (value != null) {
                firstName.text = value.getString("firstName")
                lastName.text = value.getString("lastName")
                email.text = value.getString("email")
                cellNo.text = value.getString("cellNo")
            }
        }

        uploadPicturebtn.setOnClickListener {
            val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(galleryIntent, 1000)
        }

        if (profilePicture != null) {
            uploadPicturebtn.text = "Update profile picture"
        }

        updateBtn.setOnClickListener {
            val i = Intent(applicationContext, UpdateDetails::class.java)
            startActivity(i)
        }

        backBtn.setOnClickListener {
            val i = Intent(applicationContext, Dashboard::class.java)
            startActivity(i)
        }

        logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val i = Intent(applicationContext, Login::class.java)
            startActivity(i)
            finish()
        }

        deleteBtn.setOnClickListener {
            val passwordResetDialog = AlertDialog.Builder(it.context)
            passwordResetDialog.setTitle("Delete Account")
            passwordResetDialog.setMessage("Are you sure you want to delete your account? This decision cannot be reversed.")

            passwordResetDialog.setPositiveButton("Delete Account") { _, _ ->
                val currUser = auth.currentUser
                currUser?.delete()?.addOnSuccessListener {
                    fStore.collection("users").document(currUser.uid).delete().addOnSuccessListener {
                        Toast.makeText(applicationContext, "Data successfully deleted", Toast.LENGTH_SHORT).show()
                    }.addOnFailureListener { e ->
                        Toast.makeText(applicationContext, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                    auth.signOut()
                    Toast.makeText(applicationContext, "Account successfully deleted", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(applicationContext, Login::class.java))
                    finish()
                }?.addOnFailureListener { e ->
                    Toast.makeText(applicationContext, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            passwordResetDialog.setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            passwordResetDialog.create().show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1000 && resultCode == Activity.RESULT_OK) {
            val imageUri = data?.data
            if (imageUri != null) {
                uploadImageToFirebase(imageUri)
            }
        }
    }

    private fun uploadImageToFirebase(imageUri: Uri) {
        val fileReference = storageReference.child("users/${auth.currentUser?.uid}/profile.jpg")
        fileReference.putFile(imageUri).addOnSuccessListener {
            fileReference.downloadUrl.addOnSuccessListener { uri ->
                Picasso.get().load(uri).into(profilePicture)
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
