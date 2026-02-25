package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 *
 * In this class represents the request sent to the backend to mark a quiz as completed in the application.
 * Maps the Kotlin properties to the JSON fields expected by the API using Gson's @SerializedName annotations.
 *
 */
data class CompleteQuizRequest(
    /**
     * In this property contains the unique identifier of the quiz being completed.
     * Maps to the "IDQuiz" field in the JSON request body.
     */
    @SerializedName("IDQuiz")
    val idQuiz: Int,

    /**
     * In this property contains the unique identifier of the user completing the quiz.
     * Maps to the "IDUser" field in the JSON request body.
     */
    @SerializedName("IDUser")
    val idUser: Int
)