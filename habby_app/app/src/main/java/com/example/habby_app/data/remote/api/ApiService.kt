package com.example.habby_app.data.remote.api

import com.example.habby_app.Domain.RegisterRequest
import com.example.habby_app.Domain.RegisterResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService { //Registro Usuario
    /**
     * in this function send all the user registration data to the API.
     */
    @POST("api/users/signup")
    fun registerUser(@Body request: RegisterRequest): Call<RegisterResponse>
}