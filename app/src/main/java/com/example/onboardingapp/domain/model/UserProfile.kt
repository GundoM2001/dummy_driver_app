package com.example.onboardingapp.domain.model

data class UserProfile(
    val uid: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val cellNo: String = "",
    val photoUrl: String? = null
)
