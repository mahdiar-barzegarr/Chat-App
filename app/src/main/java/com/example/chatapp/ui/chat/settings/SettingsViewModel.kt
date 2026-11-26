package com.example.chatapp.ui.chat.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {
    // TODO: بعد از آماده شدن بک‌اند، این‌ها از یک SettingsRepository خونده/نوشته بشن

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

    fun onMessageNotificationsChanged(v: Boolean) { _messageNotifications.value = v }
    fun onGroupMentionsOnlyChanged(v: Boolean) { _groupMentionsOnly.value = v }
    fun onSoundsChanged(v: Boolean) { _sounds.value = v }
    fun onShowOnlineStatusChanged(v: Boolean) { _showOnlineStatus.value = v }
    fun onReadReceiptsChanged(v: Boolean) { _readReceipts.value = v }
}