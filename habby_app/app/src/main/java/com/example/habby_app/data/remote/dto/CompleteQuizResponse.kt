package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CompleteQuizResponse(
    /**
     * In this class this  Indicate if the quiz completion request was successful.
     *  Maps the "success" field from the JSON response.
     */
    @SerializedName("success")
    val success: Boolean,

    /**
     * this proprerity contains a message from the backend regarding the quiz completion.
     *  Maps the "message" field from the JSON response.
     */
    @SerializedName("message")
    val message: String,

    /**
     * in this properity holds any additional data returned by the backend (optional).
     * Maps the "data" field from the JSON response; can be null.
     */
    @SerializedName("data")
    val data: Any? = null
)