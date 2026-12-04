package com.example.chatapp.ui.chat.verify

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.local.TokenManager
import com.example.chatapp.data.remote.request.VerifyRequest
import com.example.chatapp.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerifyViewModel @Inject constructor(
    private val repository: ApiRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        const val CODE_LENGTH = 4
        private const val RESEND_SECONDS = 60
    }

    val email: String = savedStateHandle.get<String>("email").orEmpty()

    private val _code = MutableStateFlow("")
    val code: StateFlow<String> = _code.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isVerified = MutableStateFlow(false)
    val isVerified: StateFlow<Boolean> = _isVerified.asStateFlow()

    private val _resendSeconds = MutableStateFlow(RESEND_SECONDS)
    val resendSeconds: StateFlow<Int> = _resendSeconds.asStateFlow()

    private var timerJob: Job? = null


    init {
        startResendTimer()
        Log.d("VerifyVM", "email='$email'")
    }

    fun onCodeChanged(value: String) {
        val clean = value.filter { it.isDigit() }.take(CODE_LENGTH)
        _code.value = clean
        _errorMessage.value = null
        if (clean.length == CODE_LENGTH) onVerifyClick()
    }

    fun onVerifyClick() {
        if (_isLoading.value) return
        val currentCode = _code.value
        if (currentCode.length != CODE_LENGTH) {
            _errorMessage.value = "کد $CODE_LENGTH رقمی رو کامل وارد کن"
            return
        }
        if (email.isBlank()) {
            _errorMessage.value = "ایمیل پیدا نشد، دوباره ثبت‌نام کن"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = repository.verify(VerifyRequest(code = currentCode))
                if (response.isSuccessful) {
                    _isVerified.value = true
                } else {
                    val err = response.errorBody()?.string()
                    Log.e("VerifyVM", "code=${response.code()} body=$err")
                    _errorMessage.value = when (response.code()) {
                        400, 401 -> "کد اشتباهه یا منقضی شده"
                        404 -> "کاربری با این ایمیل پیدا نشد"
                        else -> "خطا در تأیید (کد ${response.code()})"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "اتصال برقرار نشد. اینترنت یا آدرس سرور رو چک کن"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onResendClick() {
        if (_resendSeconds.value > 0) return
        _code.value = ""
        _errorMessage.value = null
        startResendTimer()
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            _resendSeconds.value = RESEND_SECONDS
            while (_resendSeconds.value > 0) {
                delay(1000)
                _resendSeconds.value -= 1
            }
        }
    }
}