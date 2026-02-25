package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.QuestionDomain
import com.example.habby_app.Domain.QuizzDomain
import com.example.habby_app.data.remote.api.QuestionApiService
import com.example.habby_app.data.remote.api.QuizzService
import javax.inject.Inject
import javax.inject.Singleton


/**
 * in this function gets questions from api and maps them to domain
 */
@Singleton
class QuestionRepository @Inject constructor(
    private val authManager: AuthManager,
    private val apiService: QuestionApiService
) {
    suspend fun getQuestion(quizId: Int): List<QuestionDomain> {
        return try {
            val response = apiService.getQuestions(quizId)
            Log.d("QuestionRepo", "Response: ${response.code()} - Body: ${response.body()}")

            if (response.isSuccessful) {
                val quizData = response.body()

                if (quizData != null) {
                    Log.d("QuestionRepo", "Quiz ID: ${quizData.idQuizz}")
                    Log.d("QuestionRepo", "Questions count: ${quizData.questions.size}")

                    // Extraemos las preguntas y las convertimos a Domain
                    val questions = quizData.questions.map { it.toDomain() }

                    // Log de cada pregunta para debug
                    questions.forEachIndexed { index, question ->
                        Log.d("QuestionRepo", "Question $index: ${question.questionText}")
                    }

                    questions
                } else {
                    Log.e("QuestionRepo", "Response body is null")
                    emptyList()
                }
            } else {
                Log.e("QuestionRepo", "Error: ${response.code()} - ${response.errorBody()?.string()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("QuestionRepo", "Exception: ${e.message}", e)
            e.printStackTrace()
            emptyList()
        }
    }
}
