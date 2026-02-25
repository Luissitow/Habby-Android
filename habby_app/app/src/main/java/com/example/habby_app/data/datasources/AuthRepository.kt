package com.example.habby_app.data.repository


import com.example.habby_app.data.remote.api.ApiService
import com.example.habby_app.Domain.RegisterRequest
import com.example.habby_app.Domain.RegisterResponse
import retrofit2.Call

/**
  Manages communication between the app and the remote API.
*/

class AuthRepository(private val api: ApiService) { //Registro Usuario
    //Calls registerUser() from ApiService

    fun registerUser(request: RegisterRequest): Call<RegisterResponse> {
        //  network request to the ApiService layer
        return api.registerUser(request)
    }

}

