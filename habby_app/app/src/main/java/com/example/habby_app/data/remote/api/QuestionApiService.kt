package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.ProfileResponse
import com.example.habby_app.data.remote.dto.QuestionResponse
import com.example.habby_app.data.remote.dto.QuizzResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path // ¡Importar Path!

interface QuestionApiService {

    /**
     * in this function gets a quizz by id from the api
     */
    @GET("api/quizzes/{quizId}")
    suspend fun getQuestions(@Path("quizId") quizId: Int): Response<QuizzResponse>
}