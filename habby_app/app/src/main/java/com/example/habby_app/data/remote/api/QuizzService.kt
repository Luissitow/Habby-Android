package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.CompleteQuizRequest
import com.example.habby_app.data.remote.dto.CompleteQuizResponse
import com.example.habby_app.data.remote.dto.QuizzResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface QuizzService {

    /**
     *
     * In the function retrieves all quizzes assigned to a specific user in the application.
     * Sends a GET request to the endpoint "api/quizzes/user/{userId}" using Retrofit,
     * passes the userId as a path parameter, and returns a Response containing a list of QuizzResponse objects.
     *
     */
    @GET("api/quizzes/user/{userId}")
    suspend fun getQuizzes(@retrofit2.http.Path("userId") userId: Int): Response<List<QuizzResponse>>


    /**
     *
     * In this function: Marks a quiz as completed within the application.
     *  Sends a POST request to the endpoint "api/quizzes/complete" with a CompleteQuizRequest object in the body,
     * and returns a Response containing a CompleteQuizResponse that indicates the result of the quiz completion.
     *
     */
    @POST("api/quizzes/complete")
    suspend fun completeQuiz(@Body request: CompleteQuizRequest): Response<CompleteQuizResponse>
}