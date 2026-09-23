package com.example.chatapp.ui.chat.chatList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.models.ChatPreview
import com.example.chatapp.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class ChatTab { ALL, DIRECT, GROUPS }

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    private val allChats: List<ChatPreview> = repository.getChats()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow(ChatTab.ALL)
    val selectedTab = _selectedTab.asStateFlow()

    val chats: StateFlow<List<ChatPreview>> = combine(_searchQuery, _selectedTab) { query, tab ->
        allChats
            .filter {
                when (tab) {
                    ChatTab.ALL -> true
                    ChatTab.DIRECT -> !it.isGroup
                    ChatTab.GROUPS -> it.isGroup
                }
            }
            .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allChats)

    fun onSearchChanged(value: String) { _searchQuery.value = value }
    fun onTabSelected(tab: ChatTab) { _selectedTab.value = tab }
}