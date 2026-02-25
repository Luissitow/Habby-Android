package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.QuestionDomain
import com.example.habby_app.Domain.RewardDomain
import com.google.gson.annotations.SerializedName


/**
 * in this function maps the question response from api to domain model
 */
data class QuestionResponse(
    @SerializedName("IDQuestion")
    val idQuestion: Int,

    @SerializedName("question")
    val questionText: String,

    @SerializedName("answer")
    val answer: String,

    @SerializedName("wrongAnswers")
    val wrongAnswers: String,


) {
    fun toDomain() = QuestionDomain(
        idQuestion = idQuestion,
        questionText = questionText,
        answer = answer,
        wrongAnswers = wrongAnswers?: "No wrong answers",
    )
}