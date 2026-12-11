package com.example.chatapp.ui.chat.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.models.UserProfile
import com.example.chatapp.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _messageNotifications = MutableStateFlow(true)
    val messageNotifications = _messageNotifications.asStateFlow()

    private val _groupMentionsOnly = MutableStateFlow(false)
    val groupMentionsOnly = _groupMentionsOnly.asStateFlow()

    private val _sounds = MutableStateFlow(true)
    val sounds = _sounds.asStateFlow()

    private val _showOnlineStatus = MutableStateFlow(true)
    val showOnlineStatus = _showOnlineStatus.asStateFlow()

    private val _readReceipts = MutableStateFlow(true)
    val readReceipts = _readReceipts.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            try {
                _profile.value = profileRepository.getMyProfile()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

            }
        }
    }

    fun onMessageNotificationsChanged(v: Boolean) { _messageNotifications.value = v }
    fun onGroupMentionsOnlyChanged(v: Boolean) { _groupMentionsOnly.value = v }
    fun onSoundsChanged(v: Boolean) { _sounds.value = v }
    fun onShowOnlineStatusChanged(v: Boolean) { _showOnlineStatus.value = v }
    fun onReadReceiptsChanged(v: Boolean) { _readReceipts.value = v }
}