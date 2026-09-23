package com.example.chatapp.models

data class ChatPreview(
    val id: String,
    val name: String,
    val avatarInitials: String,
    val avatarColor: Long,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val isGroup: Boolean = false
)
