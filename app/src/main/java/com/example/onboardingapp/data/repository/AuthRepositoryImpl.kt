package com.example.onboardingapp.data.repository

import android.net.Uri
import com.example.onboardingapp.domain.model.UserProfile
import com.example.onboardingapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val fStore: FirebaseFirestore,
    private val storage: FirebaseStorage
) : AuthRepository {

    override fun getCurrentUserUid(): String? = auth.currentUser?.uid

    override fun isUserLoggedIn(): Boolean = auth.currentUser != null

    override fun login(email: String, password: String): Flow<Result<Unit>> = taskFlow {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        cellNo: String
    ): Flow<Result<Unit>> = taskFlow {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val user = authResult.user
            ?: throw IllegalStateException("Registration succeeded but user is null")
        user.sendEmailVerification()
        val userMap = mapOf(
            "firstName" to firstName,
            "lastName" to lastName,
            "cellNo" to cellNo,
            "email" to email
        )
        fStore.collection("users").document(user.uid).set(userMap).await()
    }

    override fun getProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val listener = fStore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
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
    ): Flow<Result<Unit>> = taskFlow {
        val user = auth.currentUser ?: throw IllegalStateException("User not authenticated")
        val isEmailChanged = !email.equals(user.email, ignoreCase = true)
        if (isEmailChanged) {
            user.verifyBeforeUpdateEmail(email).await()
        }
        val edited = mutableMapOf<String, Any>(
            "firstName" to firstName,
            "lastName" to lastName,
            "cellNo" to cellNo
        )
        if (!isEmailChanged) {
            edited["email"] = email
        }
        fStore.collection("users").document(user.uid).update(edited).await()
    }

    override fun uploadProfilePicture(imageUri: Uri): Flow<Result<String>> = taskFlow {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("User not authenticated")
        val ref = storage.reference.child("users/$uid/profile.jpg")
        ref.putFile(imageUri).await()
        ref.downloadUrl.await().toString()
    }

    override fun sendPasswordReset(email: String): Flow<Result<Unit>> = taskFlow {
        auth.sendPasswordResetEmail(email).await()
    }

    override fun deleteAccount(): Flow<Result<Unit>> = taskFlow {
        val user = auth.currentUser ?: throw IllegalStateException("User not authenticated")
        val uid = user.uid
        user.delete().await()
        runCatching { fStore.collection("users").document(uid).delete().await() }
        auth.signOut()
    }

    override fun logout() {
        auth.signOut()
    }

    private fun <T> taskFlow(block: suspend () -> T): Flow<Result<T>> = flow {
        try {
            emit(Result.success(block()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
