package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 *  Represents user information received from API after
 *  for deserialize JSON responses into Kotlin objects with Gson.
 *
   to handle user data

 */
data class UserResponse(

    @SerializedName("userId")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("gender")
    val gender: String?,

    @SerializedName("dateOfBirth")
    val dateOfBirth: String?,

    @SerializedName("coins")
    val coins: Int,

)