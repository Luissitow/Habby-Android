package com.example.habby_app.data.remote.dto

/**
 * Data class representing the request payload for changing a user's password.
 *
 * @property password The new password to be set for the user.
 */
data class ChangePasswordRequest(
    val password: String
)