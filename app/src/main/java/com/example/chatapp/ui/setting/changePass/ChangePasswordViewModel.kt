package com.example.chatapp.ui.setting
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.R
import com.example.chatapp.data.remote.request.ChangePassRequest
import com.example.chatapp.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

sealed interface UiMessage {
    data class Res(@StringRes val id: Int, val arg: Int? = null) : UiMessage
    data class Raw(val text: String) : UiMessage
}

data class ChangePasswordUiState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    @StringRes val oldError: Int? = null,
    @StringRes val newError: Int? = null,
    @StringRes val confirmError: Int? = null,
    val apiError: UiMessage? = null,
    val isLoading: Boolean = false
) {
    val hasLength get() = newPassword.length >= 8
    val hasCase get() = newPassword.any { it.isUpperCase() } && newPassword.any { it.isLowerCase() }
    val hasDigit get() = newPassword.any { it.isDigit() }
    val hasSymbol get() = newPassword.any { !it.isLetterOrDigit() }

    val strength get() = listOf(hasLength, hasCase, hasDigit, hasSymbol).count { it }
}

sealed interface ChangePasswordEvent {
    data object Success : ChangePasswordEvent
    data object Failed : ChangePasswordEvent
}

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val repository: ApiRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state: StateFlow<ChangePasswordUiState> = _state.asStateFlow()

    private val _events = Channel<ChangePasswordEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onOldChange(v: String) = _state.update { it.copy(oldPassword = v, oldError = null, apiError = null) }
    fun onNewChange(v: String) = _state.update { it.copy(newPassword = v, newError = null, confirmError = null, apiError = null) }
    fun onConfirmChange(v: String) = _state.update { it.copy(confirmPassword = v, confirmError = null, apiError = null) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return

        val oldErr = if (s.oldPassword.isBlank()) R.string.error_old_empty else null
        val newErr = when {
            s.newPassword.length < 8 -> R.string.error_new_short
            s.newPassword == s.oldPassword -> R.string.error_new_same
            else -> null
        }
        val confirmErr = if (s.confirmPassword != s.newPassword) R.string.error_confirm_mismatch else null

        if (oldErr != null || newErr != null || confirmErr != null) {
            _state.update { it.copy(oldError = oldErr, newError = newErr, confirmError = confirmErr) }
            viewModelScope.launch { _events.send(ChangePasswordEvent.Failed) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, apiError = null) }
            try {
                val res = repository.change_password(
                    ChangePassRequest(
                        old_password = s.oldPassword,
                        password = s.newPassword,
                        confirm_password = s.confirmPassword
                    )
                )
                if (res.isSuccessful) {
                    _state.update { ChangePasswordUiState() }
                    _events.send(ChangePasswordEvent.Success)
                } else {
                    _state.update { it.copy(isLoading = false, apiError = parseError(res.errorBody()?.string(), res.code())) }
                    _events.send(ChangePasswordEvent.Failed)
                }
            } catch (e: IOException) {
                fail(UiMessage.Res(R.string.error_no_internet))
            } catch (e: Exception) {
                fail(UiMessage.Res(R.string.error_unknown))
            }
        }
    }

    private suspend fun fail(m: UiMessage) {
        _state.update { it.copy(isLoading = false, apiError = m) }
        _events.send(ChangePasswordEvent.Failed)
    }

    /** خطای Django: {"detail": "..."} یا {"field": ["..."]} */
    private fun parseError(body: String?, code: Int): UiMessage {
        if (!body.isNullOrBlank()) {
            try {
                val json = JSONObject(body)
                if (json.has("detail")) return UiMessage.Raw(json.getString("detail"))
                val key = json.keys().asSequence().firstOrNull()
                if (key != null) {
                    val v = json.get(key)
                    return UiMessage.Raw(if (v is JSONArray && v.length() > 0) v.getString(0) else v.toString())
                }
            } catch (_: Exception) { }
        }
        return if (code == 401) UiMessage.Res(R.string.error_session_expired)
        else UiMessage.Res(R.string.error_generic_code, code)
    }
}
