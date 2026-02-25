package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RefreshTokenRequest(
    @SerializedName("refreshToken")
    val refreshToken: String
)

data class RefreshTokenResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String?,

    @SerializedName("refreshTokenExpiresAt")
    val refreshTokenExpiresAt: Long?, // En milisegundos

    @SerializedName("message")
    val message: String?
)