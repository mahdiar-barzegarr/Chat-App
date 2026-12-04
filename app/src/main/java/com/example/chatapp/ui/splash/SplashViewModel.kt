package com.example.chatapp.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.local.TokenManager
import com.example.chatapp.data.remote.request.RefreshRequest
import com.example.chatapp.navigation.Routes
import com.example.chatapp.repository.ApiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import android.app.Application
import android.util.Log
import com.example.chatapp.utilities.isNetworkAvailable
import kotlinx.coroutines.delay
import kotlin.coroutines.cancellation.CancellationException


@HiltViewModel
class SplashViewModel @Inject constructor(
    private val app: Application,
    private val repository: ApiRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _isConnected = MutableStateFlow<Boolean?>(null)
    val isConnected = _isConnected.asStateFlow()

    private val _destination = MutableStateFlow<String?>(null)
    val destination = _destination.asStateFlow()

    init {
        checkInternet()
    }

    fun checkInternet(delayMillis: Long = 0) {
        viewModelScope.launch {
            delay(delayMillis)
            val connected = isNetworkAvailable(app)
            _isConnected.value = connected
            if (connected) checkSession()
        }
    }

    private suspend fun checkSession() {
        val refresh = tokenManager.refreshTokenFlow.first()
        Log.d("Splash", "refresh length=${refresh?.length}")

        if (refresh.isNullOrEmpty()) {
            _destination.value = Routes.LOGIN
            return
        }

        _destination.value = try {
            val res = repository.refresh(RefreshRequest(refresh))
            Log.d("Splash", "code=${res.code()} error=${res.errorBody()?.string()}")

            if (res.code() in listOf(400, 401, 403)) {
                tokenManager.clearSession()
                Routes.LOGIN
            } else {
                val access = res.body()?.access
                if (res.isSuccessful && access != null) {
                    tokenManager.saveSession(access, res.body()?.refresh ?: refresh)
                }
                Routes.CHATS
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Splash", "refresh failed", e)
            Routes.CHATS
        }
    }
}