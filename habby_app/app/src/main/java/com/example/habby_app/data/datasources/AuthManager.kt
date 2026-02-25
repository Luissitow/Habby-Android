package com.example.habby_app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.habby_app.Domain.UserDomain
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log

@Singleton
class AuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("habby_auth", Context.MODE_PRIVATE)
    private val gson = Gson()

    // StateFlow para observar cambios en el estado de sesión
    private val _sessionState = MutableStateFlow(checkInitialSessionState())
    val sessionState: StateFlow<Boolean> = _sessionState

    private val _isRefreshing = AtomicBoolean(false)

    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_REFRESH_TOKEN_EXPIRES = "refresh_token_expires"
        private const val KEY_USER = "user_data"
        private const val TAG = "AuthManager"
    }

    // Verifica el estado inicial de la sesión
    private fun checkInitialSessionState(): Boolean {
        val hasTokens = prefs.contains(KEY_ACCESS_TOKEN) &&
                prefs.contains(KEY_REFRESH_TOKEN)
        val hasUser = prefs.contains(KEY_USER)
        val isExpired = if (hasTokens) isRefreshTokenExpired() else true

        val isValid = hasTokens && hasUser && !isExpired
        Log.d(TAG, "Initial session state: hasTokens=$hasTokens, hasUser=$hasUser, isExpired=$isExpired, isValid=$isValid")

        return isValid
    }

    fun saveTokens(accessToken: String, refreshToken: String, expiresAt: Long) {
        val now = System.currentTimeMillis()

        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_REFRESH_TOKEN_EXPIRES, expiresAt)
            .apply()

        // Actualizar el estado solo si también hay un usuario guardado
        updateSessionState()
    }

    fun saveUser(user: UserDomain) {
        val userJson = gson.toJson(user)
        prefs.edit()
            .putString(KEY_USER, userJson)
            .apply()

        Log.d(TAG, "User saved: ${user.email}")

        // Actualizar el estado de sesión
        updateSessionState()
    }

    fun getUser(): UserDomain? {
        val userJson = prefs.getString(KEY_USER, null)
        return if (userJson != null) {
            try {
                gson.fromJson(userJson, UserDomain::class.java)
            } catch (e: Exception) {
                Log.e(TAG, "Error deserializing user: ${e.message}")
                null
            }
        } else {
            null
        }
    }

    fun isLoggedIn(): Boolean {
        val hasToken = prefs.contains(KEY_ACCESS_TOKEN) &&
                prefs.contains(KEY_REFRESH_TOKEN)
        val hasUser = getUser() != null
        val notExpired = !isRefreshTokenExpired()

        val isValid = hasToken && hasUser && notExpired

        Log.d(TAG, "isLoggedIn check: hasToken=$hasToken, hasUser=$hasUser, notExpired=$notExpired, result=$isValid")

        return isValid
    }

    fun getAccessToken(): String? {
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    fun getRefreshToken(): String? {
        return prefs.getString(KEY_REFRESH_TOKEN, null)
    }

    fun getRefreshTokenExpiresAt(): Long {
        return prefs.getLong(KEY_REFRESH_TOKEN_EXPIRES, 0)
    }

    fun isRefreshTokenExpired(): Boolean {
        val expiresAt = getRefreshTokenExpiresAt()
        val now = System.currentTimeMillis()
        val isExpired = expiresAt <= now
        Log.d(TAG, "Checking refresh token: expiresAt=$expiresAt, now=$now, isExpired=$isExpired")
        return isExpired
    }

    fun isRefreshTokenNearingExpiration(): Boolean {
        val expiresAt = getRefreshTokenExpiresAt()
        val now = System.currentTimeMillis()
        val timeLeft = expiresAt - now
        val threshold = 120_000L // 2 minutes
        val isNearing = timeLeft <= threshold && timeLeft > 0
        Log.d(TAG, "Refresh token time left: ${timeLeft / 1000}s, isNearing=$isNearing")
        return isNearing
    }

    fun clearSession() {
        Log.d(TAG, "=== CLEARING SESSION ===")
        prefs.edit().clear().apply()
        _sessionState.value = false
        _isRefreshing.set(false)
        Log.d(TAG, "Session cleared, sessionState set to false")
    }

    // Método privado para actualizar el estado de sesión
    private fun updateSessionState() {
        val newState = isLoggedIn()
        if (_sessionState.value != newState) {
            _sessionState.value = newState
            Log.d(TAG, "Session state updated to: $newState")
        }
    }

    fun isRefreshing(): Boolean {
        return _isRefreshing.get()
    }

    fun setRefreshing(refreshing: Boolean) {
        Log.d(TAG, "Setting refreshing state: $refreshing")
        _isRefreshing.set(refreshing)
    }

    suspend fun updateUserCoins(coins: Int) {
        val currentUser = getUser()
        if (currentUser != null) {
            saveUser(currentUser.copy(coins = coins))
        }
    }
}