package com.example.habby_app.data.repository

import com.example.habby_app.Domain.UserDomain
import com.example.habby_app.data.remote.api.LoginApiService
import com.example.habby_app.data.remote.dto.GoogleLoginRequest
import com.example.habby_app.data.remote.dto.LoginRequest
import com.example.habby_app.data.remote.dto.RefreshTokenRequest
import com.example.habby_app.data.remote.dto.UserResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log

/**
 * Manages user authentication and session data in the app
 * Intermediary between the API service and ViewModels that handles login operations, token management, and session persistence
 */
@Singleton
class LoginRepository @Inject constructor(
    private val loginApiService: LoginApiService,
    val authManager: AuthManager
) {
    private val TAG = "LoginRepository"

    /**
     * Authenticates users with email and password in the app
     * Makes API call to login endpoint, saves tokens and user data if successful, and returns domain user
     */
    suspend fun login(email: String, password: String): Result<UserDomain> {
        return withContext(Dispatchers.IO) {
            try {
                val response = loginApiService.login(
                    LoginRequest(email = email, password = password)
                )
                Log.d(TAG, "Login response: $response")

                when {
                    response.isSuccessful -> {
                        val loginResponse = response.body()
                        if (loginResponse != null && loginResponse.success && loginResponse.user != null) {
                            val userDomain = loginResponse.user.toDomain()
                            authManager.saveUser(userDomain)

                            val expiresAt = loginResponse.refreshTokenExpiresAt
                                ?: (System.currentTimeMillis() + 5 * 60 * 1000L)

                            authManager.saveTokens(
                                loginResponse.accessToken ?: "",
                                loginResponse.refreshToken ?: "",
                                expiresAt
                            )

                            Log.d(TAG, "Login successful, user: ${userDomain.email}")
                            Result.success(userDomain)
                        } else {
                            Log.e(TAG, "Login failed: ${loginResponse?.message}")
                            Result.failure(Exception(loginResponse?.message ?: "Login failed"))
                        }
                    }
                    response.code() == 401 -> {
                        Log.e(TAG, "Invalid credentials")
                        Result.failure(Exception("Invalid credentials"))
                    }
                    response.code() == 404 -> {
                        Log.e(TAG, "User not found")
                        Result.failure(Exception("User not found"))
                    }
                    else -> {
                        Log.e(TAG, "Login error: ${response.message()}")
                        Result.failure(Exception("Login error: ${response.message()}"))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Network error: ${e.message}")
                Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    /**
     * Authenticates users using their Google account in the application
     * Makes API call to Google login endpoint, saves tokens and user data if successful, or throws UserNotFoundException if user needs to sign up
     */
    suspend fun loginWithGoogle(email: String): Result<UserDomain> {
        return withContext(Dispatchers.IO) {
            try {
                val response = loginApiService.loginWithGoogle(
                    GoogleLoginRequest(email = email)
                )
                Log.d(TAG, "Google login response: $response")

                when {
                    response.isSuccessful -> {
                        val loginResponse = response.body()
                        if (loginResponse != null && loginResponse.success && loginResponse.user != null) {
                            val userDomain = loginResponse.user.toDomain()
                            authManager.saveUser(userDomain)

                            val expiresAt = loginResponse.refreshTokenExpiresAt
                                ?: (System.currentTimeMillis() + 5 * 60 * 1000L)

                            authManager.saveTokens(
                                loginResponse.accessToken ?: "",
                                loginResponse.refreshToken ?: "",
                                expiresAt
                            )

                            Log.d(TAG, "Google login successful, user: ${userDomain.email}")
                            Result.success(userDomain)
                        } else {
                            Log.e(TAG, "Google login failed: ${loginResponse?.message}")
                            Result.failure(Exception(loginResponse?.message ?: "Login with Google failed"))
                        }
                    }
                    response.code() == 404 -> {
                        Log.e(TAG, "User not found")
                        Result.failure(UserNotFoundException("User not found. Please sign up."))
                    }
                    else -> {
                        Log.e(TAG, "Google login error: ${response.message()}")
                        Result.failure(Exception("Login error: ${response.message()}"))
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Network error: ${e.message}")
                Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    /**
     * Renews expired authentication tokens to maintain user session in the application
     * Makes API call with refresh token to obtain new access token and saves updated tokens
     */
    suspend fun refreshAccessToken(): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val refreshToken: String = authManager.getRefreshToken()
                    ?: return@withContext Result.failure<String>(Exception("No refresh token available")).also {
                        Log.e(TAG, "No refresh token available")
                    }

                Log.d(TAG, "Attempting to refresh token with: $refreshToken")
                val response = loginApiService.refreshToken(RefreshTokenRequest(refreshToken))
                Log.d(TAG, "Refresh token response: $response")

                if (response.isSuccessful) {
                    val refreshResponse = response.body()
                    if (refreshResponse != null && refreshResponse.success) {
                        val expiresAt = refreshResponse.refreshTokenExpiresAt
                            ?: (System.currentTimeMillis() + 5 * 60 * 1000L)

                        authManager.saveTokens(
                            refreshResponse.accessToken,
                            refreshResponse.refreshToken ?: refreshToken,
                            expiresAt
                        )

                        Log.d(TAG, "Token refreshed successfully")
                        Log.d(TAG, "New access token: ${refreshResponse.accessToken}")
                        Log.d(TAG, "New refresh token: ${refreshResponse.refreshToken}")

                        Result.success(refreshResponse.accessToken)
                    } else {
                        Log.e(TAG, "Failed to refresh token: ${refreshResponse?.message}")
                        Result.failure(Exception(refreshResponse?.message ?: "Failed to refresh token"))
                    }
                } else {
                    Log.e(TAG, "Refresh token error: ${response.message()}")
                    Result.failure(Exception("Refresh token error: ${response.message()}"))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Network error during refresh: ${e.message}")
                Result.failure(Exception("Network error: ${e.message}"))
            }
        }
    }

    /**
     * Validates if user has an active auth session in the app
     * Checks session existence, token expiration, and refreshes token if nearing expiration
     */
    suspend fun checkIfUserIsLoggedIn(): Boolean {
        if (!authManager.isLoggedIn()) {
            Log.d(TAG, "No active session")
            return false
        }

        if (authManager.isRefreshTokenExpired()) {
            Log.d(TAG, "Session expired")
            authManager.clearSession()
            return false
        }

        if (authManager.isRefreshTokenNearingExpiration()) {
            Log.d(TAG, "Refreshing token proactively")
            val result = refreshAccessToken()
            if (result.isFailure) {
                Log.e(TAG, "Failed to refresh: ${result.exceptionOrNull()?.message}")
                authManager.clearSession()
                return false
            }
        }

        return true
    }

    fun getLoggedInUser(): UserDomain? {
        return authManager.getUser()
    }

    /**
     * Ends the user's session and removes all stored auth data in the app
     * Clears all tokens and user information from the auth manager
     */
    fun logout() {
        Log.d(TAG, "Logging out, clearing session")
        authManager.clearSession()
    }

    /**
     * Converts API user response to domain user object within the code
     * Maps UserResponse DTO fields to UserDomain model fields
     */
    private fun UserResponse.toDomain(): UserDomain {
        return UserDomain(
            id = id,
            name = name,
            email = email,
            gender = gender,
            dateOfBirth = dateOfBirth,
            coins = coins,
        )
    }
}

/**
 * Indicates that a user account was not found during auth in the app
 * Custom exception thrown when Google login fails because the user needs to create an account first
 */
class UserNotFoundException(message: String) : Exception(message)