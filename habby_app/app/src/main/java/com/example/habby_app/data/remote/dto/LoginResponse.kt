package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Represents the authentication result received from the server in the application
 * Data class that contains user data, tokens, and operation status from login API responses
 */
data class LoginResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String?,

    @SerializedName("user")
    val user: UserResponse?,

    @SerializedName("accessToken")
    val accessToken: String?,

    @SerializedName("refreshToken")
    val refreshToken: String?,

    @SerializedName("refreshTokenExpiresAt")
    val refreshTokenExpiresAt: Long?
)