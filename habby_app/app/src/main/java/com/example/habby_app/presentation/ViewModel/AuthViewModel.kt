package com.example.habby_app.presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.data.repository.AuthManager
import com.example.habby_app.data.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val authManager: AuthManager
) : ViewModel() {
    private val TAG = "AuthViewModel"

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isCheckingAuth = MutableStateFlow(true)
    val isCheckingAuth: StateFlow<Boolean> = _isCheckingAuth.asStateFlow()

    init {
        Log.d(TAG, "AuthViewModel initialized")
        observeSessionState()
        checkLoginStatus()
    }

    private fun observeSessionState() {
        viewModelScope.launch {
            authManager.sessionState.collect { isSessionActive ->
                Log.d(TAG, "Session state changed: $isSessionActive")

                if (!isSessionActive) {
                    // Si la sesión no está activa, el usuario no está logueado
                    _isLoggedIn.value = false
                    _isCheckingAuth.value = false
                } else {
                    // Si hay sesión, verificar su validez
                    checkLoginStatus()
                }
            }
        }
    }

    fun checkLoginStatus() {
        viewModelScope.launch {
            _isCheckingAuth.value = true

            try {
                val isLoggedIn = loginRepository.checkIfUserIsLoggedIn()
                Log.d(TAG, "Login status check result: $isLoggedIn")
                _isLoggedIn.value = isLoggedIn
            } catch (e: Exception) {
                Log.e(TAG, "Error checking login status: ${e.message}", e)
                _isLoggedIn.value = false
            } finally {
                _isCheckingAuth.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            Log.d(TAG, "Logging out user")
            loginRepository.logout()
            _isLoggedIn.value = false
        }
    }

    // Método para forzar una actualización del estado
    fun refreshAuthState() {
        Log.d(TAG, "Forcing auth state refresh")
        checkLoginStatus()
    }
}