package com.example.chatapp.ui.chat.login

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.local.TokenManager
import com.example.chatapp.data.remote.request.LoginRequest
import com.example.chatapp.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: ApiRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoginSuccess = MutableStateFlow(false)
    val isLoginSuccess: StateFlow<Boolean> = _isLoginSuccess.asStateFlow()

    fun onEmailChanged(value: String) {
        _email.value = value
        _errorMessage.value = null
    }

    fun onPasswordChanged(value: String) {
        _password.value = value
        _errorMessage.value = null
    }

    fun onLoginClick() {
        if (_isLoading.value) return

        val currentEmail = _email.value.trim()
        val currentPassword = _password.value

        when {
            currentEmail.isBlank() || currentPassword.isBlank() -> {
                _errorMessage.value = "ایمیل و رمز عبور رو وارد کن"
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(currentEmail).matches() -> {
                _errorMessage.value = "فرمت ایمیل درست نیست"
                return
            }
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = repository.login(LoginRequest(currentEmail, currentPassword))

                if (response.isSuccessful) {
                    val body = response.body()
                    val access = body?.accessToken
                    val refresh = body?.refreshToken
                    if (access != null && refresh != null) {
                        tokenManager.saveSession(
                            accessToken = access,
                            refreshToken = refresh,
                        )
                        _isLoginSuccess.value = true
                    } else {
                        _errorMessage.value = "پاسخ سرور نامعتبره"
                    }
                } else {
                    _errorMessage.value = when (response.code()) {
                        400, 401 -> "ایمیل یا رمز عبور اشتباهه"
                        else -> "خطا در ورود (کد ${response.code()})"
                    }
                }
            } catch (e: Exception) {
                Log.e("LoginVM", "login failed", e)
                _errorMessage.value = "اتصال برقرار نشد: ${e.javaClass.simpleName}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onForgotPasswordClick() {
        // TODO: navigate to forgot-password flow
    }
}