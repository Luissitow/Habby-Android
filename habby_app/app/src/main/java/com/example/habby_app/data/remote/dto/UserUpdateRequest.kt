package com.example.habby_app.data.remote.dto

data class UserUpdateRequest(
    val name: String,
    val email: String,
    val gender: String?,
    val dateOfBirth: String?
)