package com.example.onboardingapp.data.repository

import android.net.Uri
import com.example.onboardingapp.domain.model.UserProfile
import com.example.onboardingapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val fStore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : AuthRepository {

    override fun getCurrentUserUid(): String? = auth.currentUser?.uid

    override fun isUserLoggedIn(): Boolean = auth.currentUser != null

    override fun login(email: String, password: String): Flow<Result<Unit>> = callbackFlow {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    trySend(Result.success(Unit))
                } else {
                    trySend(Result.failure(task.exception ?: Exception("Login failed")))
                }
            }
        awaitClose {}
    }

    override fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        cellNo: String
    ): Flow<Result<Unit>> = callbackFlow {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid ?: ""
                    auth.currentUser?.sendEmailVerification()
                    val userMap = hashMapOf<String, Any>(
                        "firstName" to firstName,
                        "lastName" to lastName,
                        "cellNo" to cellNo,
                        "email" to email
                    )
                    fStore.collection("users").document(uid).set(userMap)
                        .addOnSuccessListener {
                            trySend(Result.success(Unit))
                        }
                        .addOnFailureListener { e ->
                            trySend(Result.failure(e))
                        }
                } else {
                    trySend(Result.failure(task.exception ?: Exception("Registration failed")))
                }
            }
        awaitClose {}
    }

    override fun getProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val listener = fStore.collection("users").document(uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val profile = UserProfile(
                        uid = uid,
                        firstName = snapshot.getString("firstName") ?: "",
                        lastName = snapshot.getString("lastName") ?: "",
                        email = snapshot.getString("email") ?: "",
                        cellNo = snapshot.getString("cellNo") ?: ""
                    )
                    trySend(profile)
                } else {
                    trySend(null)
                }
            }
        awaitClose { listener.remove() }
    }

    override fun updateProfile(
        firstName: String,
        lastName: String,
        cellNo: String,
        email: String
    ): Flow<Result<Unit>> = callbackFlow {
        val user = auth.currentUser
        if (user != null) {
            user.updateEmail(email).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val edited = hashMapOf<String, Any>(
                        "email" to email,
                        "firstName" to firstName,
                        "lastName" to lastName,
                        "cellNo" to cellNo
                    )
                    fStore.collection("users").document(user.uid).update(edited)
                        .addOnSuccessListener { trySend(Result.success(Unit)) }
                        .addOnFailureListener { e -> trySend(Result.failure(e)) }
                } else {
                    trySend(Result.failure(task.exception ?: Exception("Failed to update email")))
                }
            }
        } else {
            trySend(Result.failure(Exception("User not authenticated")))
        }
        awaitClose {}
    }

    override fun uploadProfilePicture(imageUri: Uri): Flow<Result<String>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            val ref = storage.reference.child("users/$uid/profile.jpg")
            ref.putFile(imageUri).addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUri ->
                    trySend(Result.success(downloadUri.toString()))
                }.addOnFailureListener { e ->
                    trySend(Result.failure(e))
                }
            }.addOnFailureListener { e ->
                trySend(Result.failure(e))
            }
        } else {
            trySend(Result.failure(Exception("User not authenticated")))
        }
        awaitClose {}
    }

    override fun sendPasswordReset(email: String): Flow<Result<Unit>> = callbackFlow {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { trySend(Result.success(Unit)) }
            .addOnFailureListener { e -> trySend(Result.failure(e)) }
        awaitClose {}
    }

    override fun deleteAccount(): Flow<Result<Unit>> = callbackFlow {
        val user = auth.currentUser
        if (user != null) {
            val uid = user.uid
            user.delete().addOnSuccessListener {
                fStore.collection("users").document(uid).delete()
                auth.signOut()
                trySend(Result.success(Unit))
            }.addOnFailureListener { e ->
                trySend(Result.failure(e))
            }
        } else {
            trySend(Result.failure(Exception("User not authenticated")))
        }
        awaitClose {}
    }

    override fun logout() {
        auth.signOut()
    }
}
