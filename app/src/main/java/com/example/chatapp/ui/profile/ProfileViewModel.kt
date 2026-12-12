package com.example.chatapp.ui.profile


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.remote.response.ProfileResponse
import com.example.chatapp.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ApiRepository
) : ViewModel() {

    private val _profile = MutableStateFlow<ProfileResponse?>(null)
    val profile = _profile.asStateFlow()

    private val _hasError = MutableStateFlow(false)
    val hasError = _hasError.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _hasError.value = false
            try {
                val response = repository.profile()
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    _profile.value = body
                } else {
                    Log.e("Profile", "load failed: ${response.code()}")
                    _hasError.value = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Profile", "load failed", e)
                _hasError.value = true
            }
        }
    }
}