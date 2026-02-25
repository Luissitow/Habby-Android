package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Represents the user's email when authenticating with Google in the app
 * Data transfer object that encapsulates the email for Google login API requests
 */
data class GoogleLoginRequest(
    @SerializedName("email")
    val email: String
)