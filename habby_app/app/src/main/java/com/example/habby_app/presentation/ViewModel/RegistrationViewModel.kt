package com.example.habby_app.presentation.ViewModel

import android.content.ContentValues.TAG
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialResponse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.RegisterRequest
import com.example.habby_app.Domain.RegisterResponse
import com.example.habby_app.Domain.usecase.HandleGoogleSignIn
import com.example.habby_app.Domain.usecase.RegisterStory
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
import kotlin.String

/**
   ViewModel for user registration case

   - Injects two use cases:
       RegisterStory: handles API registration requests.
       HandleGoogleSignIn: parses Google sign-in credentials.
 */
@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val registerStory: RegisterStory,        // UseCase for signing up on backend API
    private val handleGoogleSignIn: HandleGoogleSignIn // Use case Google Sign-In results

) : ViewModel() {
    // Holds UserID after Success
    private val _registrationUserId = MutableStateFlow<String?>(null)
    val registrationUserId: StateFlow<String?> get() = _registrationUserId

    // Add a StateFlow for error messages
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    /**
       Handle user registration process.
       Notifies the UI when the registration succeeds or fails.

       - Uses the RegisterStory use case to send the process (credentials) to the backend.
       - Wait for Retrofit response
       - Updates the StateFlows
     */
    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            Log.d("SignUpDebug", "Ejecutando registerStory con request: $request")
            registerStory.execute(request).enqueue(object : Callback<RegisterResponse> {
                override fun onResponse(
                    call: Call<RegisterResponse>,
                    response: Response<RegisterResponse>
                ) {
                    if (response.isSuccessful) {
                        _registrationUserId.value = response.body()?.userId?.toString()
                        Log.d("SignUpDebug", "onResponse userId: ${_registrationUserId.value}")
                    } else {
                        // Handle error response
                        val errorBody = response.errorBody()?.string()
                        // Check for duplicate email error
                        if (errorBody?.contains("Duplicate entry") == true) {
                            _errorMessage.value = "Email already registered"
                        } else {
                            // Generic error message
                            _errorMessage.value = "Registration failed"
                        }
                        // Send to debug log
                        Log.e("SignUpDebug", "Error response: $errorBody")
                    }
                }

                override fun onFailure(
                    call: Call<RegisterResponse>,
                    t: Throwable
                ) {
                    _registrationUserId.value = null
                    Log.e("SignUpDebug", "Fail in the Sign Up", t)
                    _registrationUserId.value = null
                }
            })
        }
    }


    /**
     * handleGoogleSignInResult function Handles the result of a Google Sign-In authentication attempt in the application.
     *
     *
     * Within the code, this function launches a coroutine to handle the asynchronous operations,
     *  parses the Google credential response, creates a registration request with the obtained data,
     *  and delegates to the register function to complete the user registration process.
     */
    fun handleGoogleSignInResult(result: androidx.credentials.GetCredentialResponse) {
        viewModelScope.launch {

            // Parse the Google credential response to extract user information
            val googleUser = handleGoogleSignIn.execute(result)

            // Log the retrieved email for debugging purposes
            if (googleUser != null) {
                Log.d("SignUpDebug", "Google user email: ${googleUser.email}")

                // Create a registration request with Google user data
                // Note: Gender, date of birth, and password are null for Google sign-in users
                val request = RegisterRequest(

                    name = googleUser.displayName ?: "",
                    email = googleUser.email,
                    gender = null,
                    dateOfBirth = null,
                    coins = 0,
                    password = null
                )
                register(request)
            } else {

                // Log error when credential parsing fails
                Log.e("SignUpDebug", "Google sign-in parsing failed")
            }
        }
    }

    // Optional: Clear error message after it has been handled
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

}

