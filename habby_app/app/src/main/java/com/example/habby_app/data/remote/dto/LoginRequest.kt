package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Represents the user credentials for email/password authentication in the app
 * Data class that encapsulates login information for API requests
 */
data class LoginRequest(
    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String
)