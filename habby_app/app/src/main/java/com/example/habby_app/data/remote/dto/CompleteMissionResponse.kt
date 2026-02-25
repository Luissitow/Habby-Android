package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CompleteMissionResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: Any? = null
)