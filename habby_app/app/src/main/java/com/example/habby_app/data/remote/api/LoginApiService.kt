package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.GoogleLoginRequest
import com.example.habby_app.data.remote.dto.LoginRequest
import com.example.habby_app.data.remote.dto.LoginResponse
import com.example.habby_app.data.remote.dto.RefreshTokenRequest
import com.example.habby_app.data.remote.dto.RefreshTokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Handles user authentication in the application
 * Defines the API endpoints for login operations using Retrofit
 */

interface LoginApiService {

    /**
     * Authenticates users with email and password in the application
     * Makes a POST request to the login endpoint and returns the authentication response
     */
    @POST("api/users/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    /**
     * Authenticates users using their Google account in the application
     * Makes a POST request to the Google login endpoint with the Google token
     */
    @POST("api/users/login/google")
    suspend fun loginWithGoogle(
        @Body request: GoogleLoginRequest
    ): Response<LoginResponse>

    /**
     * Renews the user's access token when it expires in the application
     * Makes a POST request to refresh the authentication token using the refresh token
     */
    @POST("api/users/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<RefreshTokenResponse>
}