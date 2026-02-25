package com.example.habby_app.Domain

/**
 * Domain model representing a User
 *
 * This data class encapsulates the essential information of
 * a the user later use all this information in the app
 */
data class UserDomain(
    val id: Int,
    val name: String,
    val email: String,
    val gender: String?,
    val dateOfBirth: String?,
    val coins: Int,
)