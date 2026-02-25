package com.example.habby_app.presentation.ViewModel

import android.util.Log
import androidx.credentials.GetCredentialResponse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.UserDomain
import com.example.habby_app.Domain.usecase.HandleGoogleSignIn
import com.example.habby_app.data.repository.LoginRepository
import com.example.habby_app.data.repository.UserNotFoundException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Manages login UI state and user authentication logic in the app
 * ViewModel that handles user input validation, login operations, and exposes auth state to the UI layer
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginRepository: LoginRepository,
    private val handleGoogleSignIn: HandleGoogleSignIn
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Initial)
    val loginState: StateFlow<LoginState> = _loginState

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    fun onEmailChanged(email: String) {
        _email.value = email
    }

    fun onPasswordChanged(password: String) {
        _password.value = password
    }

    fun login() {
        val currentEmail = _email.value
        val currentPassword = _password.value

        if (currentEmail.isBlank() || currentPassword.isBlank()) {
            _loginState.value = LoginState.Error("Email and password cannot be empty")
            return
        }

        if (!isValidEmail(currentEmail)) {
            _loginState.value = LoginState.Error("Please enter a valid email address")
            return
        }

        if (currentPassword.length < 6) {
            _loginState.value = LoginState.Error("Password must be at least 6 characters long")
            return
        }

        _loginState.value = LoginState.Loading

        viewModelScope.launch {
            try {
                val result = loginRepository.login(currentEmail, currentPassword)
                result.fold(
                    onSuccess = { user ->
                        _loginState.value = LoginState.Success(user)
                    },
                    onFailure = { error ->
                        _loginState.value = LoginState.Error(error.message ?: "Unknown error occurred")
                    }
                )
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Network error: ${e.message}")
            }
        }
    }

    /**
     * Processes Google Sign-In auth result in the app
     * Extracts user credentials from Google response, attempts login via repository, and handles different auth outcomes
     */
    fun handleGoogleSignInResult(result: GetCredentialResponse) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            try {
                val googleUser = handleGoogleSignIn.execute(result)

                if (googleUser != null) {
                    Log.d("LoginDebug", "Google user email: ${googleUser.email}")

                    val loginResult = loginRepository.loginWithGoogle(googleUser.email)

                    loginResult.fold(
                        onSuccess = { user ->
                            Log.d("LoginDebug", "Login successful: ${user.name}")
                            _loginState.value = LoginState.Success(user)
                        },
                        onFailure = { error ->
                            when (error) {
                                is UserNotFoundException -> {
                                    Log.d("LoginDebug", "User not found, redirecting to sign up")
                                    _loginState.value = LoginState.UserNotFound
                                }
                                else -> {
                                    Log.e("LoginDebug", "Login error: ${error.message}")
                                    _loginState.value = LoginState.Error(
                                        error.message ?: "Login with Google failed"
                                    )
                                }
                            }
                        }
                    )
                } else {
                    Log.e("LoginDebug", "Failed to parse Google credentials")
                    _loginState.value = LoginState.Error("Failed to process Google sign-in")
                }
            } catch (e: Exception) {
                Log.e("LoginDebug", "Exception during Google sign-in", e)
                _loginState.value = LoginState.Error("Error: ${e.message}")
            }
        }
    }

    /**
     * Resets the login state to initial condition in the app
     * Clears any error or loading states by setting state back to Initial
     */
    fun resetState() {
        _loginState.value = LoginState.Initial
    }

    /**
     * Validate email format using regex within the code
     * Returns true if email matches the required format and false otherwise
     */
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+".toRegex()
        return email.matches(emailRegex)
    }
}

/**
 * Represents the different states of the login process in the app
 * Sealed class that defines all login states: initial, loading, success, error, and user not found
 */
sealed class LoginState {
    object Initial : LoginState()
    object Loading : LoginState()
    data class Success(val user: UserDomain) : LoginState()
    data class Error(val message: String) : LoginState()
    object UserNotFound : LoginState()
}