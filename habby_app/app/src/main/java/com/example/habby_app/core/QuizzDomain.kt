package com.example.habby_app.Domain

/**
 *
 * in this class: represents the domain model for a quiz in the application.
 * in the code: used internally in the app to handle quiz data, including ID, category, description, status, rewards, and questions.
 *
 */
data class QuizzDomain(
    val idQuizz: Int,
    val responseVerification: Int,
    val category: String,
    val description: String,
    val date: String,
    val avalaible: Int,
    val experience: Int,
    val isCompleted: Boolean,
    val rewards: List<RewardDomain>,
    val questions: List<QuestionDomain>?
)