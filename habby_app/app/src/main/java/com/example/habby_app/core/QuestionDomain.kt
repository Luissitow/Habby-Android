package com.example.habby_app.Domain

/**
 * in this function defines question data for domain layer
 */
data class QuestionDomain(
    val idQuestion: Int,
    val questionText: String,
    val answer: String,
    val wrongAnswers: String
)