package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.QuizzDomain
import com.example.habby_app.data.remote.api.MissionApiService
import com.example.habby_app.data.remote.api.QuizzService
import com.example.habby_app.data.remote.dto.CompleteMissionRequest
import com.example.habby_app.data.remote.dto.CompleteQuizRequest
import javax.inject.Inject
import javax.inject.Singleton

/**
 *
 * in this class: singleton repository that manages quiz-related operations in the application.
 * in the code: interacts with AuthManager to get the current user and with QuizzService API to fetch or complete quizzes.
 *
 */
@Singleton
class QuizzRepository @Inject constructor(
    private val authManager: AuthManager,
    private val apiService: QuizzService
) {

    /**
     *
     * in this function: retrieves all quizzes for the currently logged-in user.
     * in the code: gets the user ID from AuthManager, calls the API via QuizzService,
     * logs the response, maps the API DTOs to domain models, and handles exceptions returning an empty list if something fails.
     *
     */
    suspend fun getQuizzes(): List<QuizzDomain> {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No user logged in")
            val response = apiService.getQuizzes(userId)
            Log.d("QuizzesRepo", "Response: ${response.code()} ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.map { it.toDomain() } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     *
     * in this function: marks a quiz as completed for the currently logged-in user.
     * in the code: gets the user ID from AuthManager, creates a CompleteQuizRequest, sends it via QuizzService,
     * logs all requests and responses, delays for UI purposes, and returns a Result containing the success message or an exception if it fails.
     *
     */
    suspend fun completeQuiz(quizId: Int): Result<String> {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No user logged in")

            val request = CompleteQuizRequest(
                idQuiz = quizId,
                idUser = userId
            )

            Log.d("QuizRepo", "=== COMPLETING QUIZ ===")
            Log.d("QuizRepo", "Request: $request")

            val response = apiService.completeQuiz(request)

            Log.d("QuizRepo", "Response code: ${response.code()}")
            Log.d("QuizRepo", "Response body: ${response.body()}")

            if (response.isSuccessful) {
                val body = response.body()
                Log.d("QuizRepo", "Quiz completed successfully: ${body?.message}")

                kotlinx.coroutines.delay(500)

                Result.success(body?.message ?: "Quiz completed successfully")
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e("QuizRepo", "Error completing quiz: ${response.code()} - $errorBody")
                Result.failure(Exception("Error completing quiz: ${response.code()} - $errorBody"))
            }
        } catch (e: Exception) {
            Log.e("QuizRepo", "Exception completing quiz", e)
            Result.failure(e)
        }
    }

}