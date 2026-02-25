package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.ProfileDomain
import com.example.habby_app.Domain.UserDomain
import com.example.habby_app.data.remote.api.MissionApiService
import com.example.habby_app.data.remote.api.PerfilApiService
import com.example.habby_app.data.remote.dto.UserUpdateRequest
import com.example.habby_app.data.remote.dto.UserResponse
import com.example.habby_app.data.remote.dto.ChangePasswordRequest
import javax.inject.Inject
import org.json.JSONObject
import com.example.habby_app.util.DateUtils
import javax.inject.Singleton

/**
 * Acts as the profile data access layer for the app by coordinating API calls and auth state.
 * Implements network requests to fetch stats, update user data, change password, and map DTOs to domain.
 *
 */
@Singleton
class ProfileRepository @Inject constructor(
    private val apiService: PerfilApiService,
    private val authManager: AuthManager
) {

    /**
     * Fetches the current user's stats from the backend using the stored auth user ID.
     * Calls the remote API, logs the response, maps DTOs to domain, and returns an empty list on failure.
     *
     */
    suspend fun getStats(): List<ProfileDomain> {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No logged-in user")
            val response = apiService.getStats(userId)
            Log.d("ProfileRepo", "Response: ${response.code()} ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.map { it.toDomain() } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Updates the current user's profile data on the backend and persists the result locally.
     * Normalizes input date, sends update request, maps successful responses to domain or falls back to local copy.
     *
     */
    suspend fun updateUser(name: String, email: String, gender: String?, dateOfBirth: String?): Result<UserDomain> {
        return try {
            val current = authManager.getUser() ?: return Result.failure(IllegalStateException("No logged-in user"))

            val normalizedDate = DateUtils.normalizeDateInput(dateOfBirth)

            val response = apiService.updateUser(
                userId = current.id,
                request = UserUpdateRequest(
                    name = name,
                    email = email,
                    gender = gender,
                    dateOfBirth = normalizedDate
                )
            )

            if (response.isSuccessful) {
                val body = response.body()
                val domain = if (body != null) {
                    body.toDomain()
                } else {
                    current.copy(
                        name = name,
                        email = email,
                        gender = gender,
                        dateOfBirth = normalizedDate ?: current.dateOfBirth
                    )
                }
                authManager.saveUser(domain)
                Result.success(domain)
            } else {
                val errorBody = response.errorBody()?.string()
                val detailed = errorBody?.let { parseBackendError(it) }
                Result.failure(Exception(detailed ?: "Error ${response.code()} updating user"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Extracts a human-readable error message from a raw backend error payload.
     * Parses JSON fields like "error" and "details" and combines them if present.
     *
     */
    private fun parseBackendError(raw: String): String? {
        return try {
            val json = JSONObject(raw)
            val details = json.optString("details").takeIf { it.isNotBlank() }
            val error = json.optString("error").takeIf { it.isNotBlank() }
            listOfNotNull(error, details).joinToString(": ").ifBlank { null }
        } catch (_: Exception) { null }
    }

    /**
     * Maps a UserResponse DTO into a UserDomain model for use in business logic and UI.
     * Transfers primitive fields directly without transformation.
     *
     */
    private fun UserResponse.toDomain(): UserDomain = UserDomain(
        id = id,
        name = name,
        email = email,
        gender = gender,
        dateOfBirth = dateOfBirth,
        coins = coins
    )

    /**
     * Sends a password change request for the current user to the backend.
     * Uses the stored auth user ID and returns success or failure based on the HTTP response.
     *
     */
    suspend fun changePassword(newPassword: String): Result<Unit> {
        return try {
            val current = authManager.getUser() ?: return Result.failure(IllegalStateException("No logged-in user"))
            val response = apiService.changePassword(current.id, ChangePasswordRequest(password = newPassword))
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception("Error ${response.code()} changing password"))
        } catch (e: Exception) { Result.failure(e) }
    }
}
