package com.example.chatapp.repository

import com.example.chatapp.models.ChatPreview
import javax.inject.Inject
import javax.inject.Singleton

interface ChatRepository {
    suspend fun getChats(): List<ChatPreview>
}

@Singleton
class DummyChatRepository @Inject constructor() : ChatRepository {
    override suspend fun getChats(): List<ChatPreview> = listOf(
        ChatPreview("1", "Sara Nikoo", "SN", 0xFF6B4A4A, "Sounds good. I'll push the release tonight.", "09:41", unreadCount = 2, isOnline = true, isGroup = false),
        ChatPreview("2", "Backend Team", "BT", 0xFF3B4A6B, "typing…", "09:12", unreadCount = 5, isTyping = true, isGroup = true),
        ChatPreview("3", "Amir Rahimi", "AR", 0xFF5A4A6B, "You: Sure, looking at it now.", "Yesterday", isOnline = true, isGroup = false),
        ChatPreview("4", "Daniel Park", "DP", 0xFF4A4A4A, "Thanks!", "Tue", isGroup = false),
        ChatPreview("5", "Design Crit", "DC", 0xFF3B5A4A, "Maya: Looks clean. The copy is clear.", "Mon", isGroup = true),
    )
}