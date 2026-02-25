package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.QuizzDomain
import com.google.gson.annotations.SerializedName
/**
 *
 * In this class represents a quiz retrieved from the backend in the application.
 *  Maps the JSON response fields to Kotlin properties using Gson's @SerializedName annotations.
 *              Contains all quiz details including ID, category, description, status, rewards, and questions.
 *
 */
data class QuizzResponse(
    /**
     * in this property Unique identifier of the quiz.
     * Maps to the "IDQuiz" field in the JSON response.
     */
    @SerializedName("IDQuiz")
    val idQuizz: Int,

    /**
     * in this verification value related to the user's responses (used internally in the app).
     * Maps to the "responseVerification" field in the JSON response.
     */
    @SerializedName("responseVerification")
    val responseVerification: Int,

    /**
     * in this property Category of the quiz.
     *  Maps to the "category" field in the JSON response.
     */
    @SerializedName("category")
    val category: String,

    /**
     * in this property Description of the quiz.
     *  Maps to the "quizDescription" field in the JSON response.
     */
    @SerializedName("quizDescription")
    val description: String,

    /**
     * in this property Date when the quiz was created.
     * Maps to the "dateOfCreation" field in the JSON response.
     */
    @SerializedName("dateOfCreation")
    val date: String,

    /**
     * in this property Indicates if the quiz is currently available.
     * Maps to the "avalaible" field in the JSON response.
     */
    @SerializedName("avalaible")
    val avalaible: Int,

    /**
     * in this property Experience points awarded for completing the quiz.
     *  Maps to the "experience" field in the JSON response.
     */
    @SerializedName("experience")
    val experience: Int,

    /**
     * in this property  Indicates if the quiz has been completed by the user.
     * IN THE CODE: Maps to the "isCompleted" field in the JSON response.
     */
    @SerializedName("isCompleted")
    val isCompleted: Int,

    /**
     * in this property List of rewards associated with the quiz.
     *  Maps to the "rewards" field in the JSON response.
     */
    @SerializedName("rewards")
    val rewards: List<RewardResponse>,

    /**
     * in this property  List of questions that belong to the quiz.
     * Maps to the "questions" field in the JSON response.
     */
    @SerializedName("questions")
    val questions: List<QuestionResponse>
) {
    /**
     *
     * in this property Converts the QuizzResponse DTO into the domain model QuizzDomain used in the app.
     * Maps each property and transforms nested rewards and questions to their domain equivalents.
     *
     */
    fun toDomain() = QuizzDomain(
        idQuizz = idQuizz,
        responseVerification = responseVerification,
        category = category,
        description = description,
        date = date,
        avalaible = avalaible,
        experience = experience,
        isCompleted = isCompleted == 1,
        rewards = rewards.map { it.toDomain() },
        questions = questions.map { it.toDomain() }
    )
}
