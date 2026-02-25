package com.example.habby_app.Domain

/**
 * Domain model representing a Google authenticated user.
 *
 * This data class encapsulates the essential information of a user who has successfully
 * authenticated through Google Sign-In.
 *
 */
data class GoogleUserDomain(
    val id: String?,
    val displayName: String?,
    val idToken: String?,
    val email: String,
)