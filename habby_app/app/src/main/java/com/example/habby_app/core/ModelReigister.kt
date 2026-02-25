package com.example.habby_app.Domain
/**
   - the information needed to register a new user
   - Holds user data such as name, email, gender, and password.
   - defines data for domain layer
 */
data class RegisterRequest(
    val name: String,
    val email: String?,
    val gender: String?,
    val dateOfBirth: String?,
    val coins: Int = 0,
    val password: String?
)
//  Represents the server’s response after a registration request.
data class RegisterResponse(
    val userId: Int? = null
)
