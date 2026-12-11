package com.example.chatapp.repository

import com.example.chatapp.data.remote.api.ApiService
import com.example.chatapp.data.remote.response.ProfileResponse
import com.example.chatapp.models.UserProfile
import jakarta.inject.Inject
import jakarta.inject.Singleton
import java.io.IOException

class ProfileRepository @Inject constructor(
    private val api: ApiService
) {
    suspend fun getMyProfile(): UserProfile {
        val response = api.profile()
        if (!response.isSuccessful) throw IOException("HTTP ${response.code()}")
        val body = response.body() ?: throw IOException("Empty response")
        return body.toUserProfile()
    }
}

private fun ProfileResponse.toUserProfile() = UserProfile(
    fullName = user.fullName,
    username = user.username,
    email = user.email,
    bio = bio.orEmpty(),
    avatarInitials = user.fullName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() },
    isOnline = true
)