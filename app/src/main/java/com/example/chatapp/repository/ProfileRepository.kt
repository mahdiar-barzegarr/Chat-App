package com.example.chatapp.repository

import com.example.chatapp.models.UserProfile
import jakarta.inject.Inject
import jakarta.inject.Singleton

interface ProfileRepository {
    suspend fun getMyProfile(): UserProfile
}

@Singleton
class DummyProfileRepository @Inject constructor() : ProfileRepository {
    override suspend fun getMyProfile() = UserProfile(
        fullName = "Alex Morgan",
        username = "alexm",
        email = "alex.morgan@mohandesi.app",
        bio = "Backend engineer. Building things that talk to each other.",
        avatarInitials = "AM",
        isOnline = true
    )
}