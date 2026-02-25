package com.example.habby_app.Domain.usecase

import com.example.habby_app.data.repository.AuthRepository
import com.example.habby_app.Domain.RegisterRequest
import com.example.habby_app.Domain.RegisterResponse
import retrofit2.Call
/**
 Handle Sign up credential response
    - intermediary between the ViewModel  and  repository.
*/
class RegisterStory(private val repository: AuthRepository) {
    /**
    - Sends users registration redentials to the backend API.
     - Calls the `registerUser()` method inside `AuthRepository`.
     */
    fun execute(request: RegisterRequest): Call<RegisterResponse> {
        // Delegates the network operation to the repository layer
        return repository.registerUser(request)
    }
}