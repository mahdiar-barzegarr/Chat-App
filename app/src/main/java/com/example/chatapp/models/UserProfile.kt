package com.example.chatapp.models

data class UserProfile(
    val fullName: String,
    val username: String,
    val email: String,
    val bio: String,
    val avatarInitials: String,
    val isOnline: Boolean
)
