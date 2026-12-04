package com.example.chatapp.ui.chat.register

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.local.TokenManager
import com.example.chatapp.data.remote.request.RegisterRequest
import com.example.chatapp.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val apiRepository: ApiRepository,
    private val tokenManager: TokenManager
) : ViewModel()
{
    private val _fullName = MutableStateFlow("")
    val fullName: StateFlow<String> = _fullName


    private val _username = MutableStateFlow("")
    val username = _username.asStateFlow()
    fun onUsernameChanged(v: String) { _username.value = v }

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()
    fun onEmailChanged(v: String) { _email.value = v }

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _isRegisterSuccess = MutableStateFlow(false)
    val isRegisterSuccess: StateFlow<Boolean> = _isRegisterSuccess

    fun onFullNameChanged(value: String) {
        _fullName.value = value
        _errorMessage.value = null
    }


    fun onPasswordChanged(value: String) {
        _password.value = value
        _errorMessage.value = null
    }

    fun onConfirmPasswordChanged(value: String) {
        _confirmPassword.value = value
        _errorMessage.value = null
    }

    fun onCreateAccountClick() {

        val validationError = validate()

        if(validationError != null){

            _errorMessage.value = validationError
            return

        }


        viewModelScope.launch {


            try {

                _isLoading.value=true


                val response = apiRepository.register(

                    RegisterRequest(

                        fullName = _fullName.value,

                        username = _username.value,

                        email= _email.value,

                        password = _password.value

                    )

                )


                if (response.isSuccessful) {
                    val body = response.body()
                    val refresh = body?.refresh_token
                    Log.d("RegisterVM", "has refresh=${refresh != null}")

                    if (!refresh.isNullOrEmpty()) {
                        tokenManager.saveSession(body?.access_token.orEmpty(), refresh)
                        _isRegisterSuccess.value = true
                    } else {
                        _errorMessage.value = "رفرش توکن دریافت نشد"
                    }
                }


            }catch(e:Exception){

                _errorMessage.value =
                    e.message

            }
            finally {

                _isLoading.value=false

            }

        }

    }

    private fun validate(): String? {
        return when {
            _fullName.value.isBlank() -> "لطفاً نام کامل رو وارد کن"
            _password.value.length < 6 -> "رمز عبور باید حداقل ۶ کاراکتر باشه"
            _password.value != _confirmPassword.value -> "رمز عبور و تکرار اون یکی نیستن"
            else -> null
        }
    }
}

