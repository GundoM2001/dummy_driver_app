package com.example.onboardingapp.domain.repository

import android.net.Uri
import com.example.onboardingapp.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUserUid(): String?
    fun isUserLoggedIn(): Boolean
    fun login(email: String, password: String): Flow<Result<Unit>>
    fun register(email: String, password: String, firstName: String, lastName: String, cellNo: String): Flow<Result<Unit>>
    fun getProfile(uid: String): Flow<UserProfile?>
    fun updateProfile(firstName: String, lastName: String, cellNo: String, email: String): Flow<Result<Unit>>
    fun uploadProfilePicture(imageUri: Uri): Flow<Result<String>>
    fun sendPasswordReset(email: String): Flow<Result<Unit>>
    fun deleteAccount(): Flow<Result<Unit>>
    fun logout()
}
