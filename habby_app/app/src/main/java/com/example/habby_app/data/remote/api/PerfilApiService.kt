
package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.MissionResponse
import com.example.habby_app.data.remote.dto.ProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.PATCH
import com.example.habby_app.data.remote.dto.UserResponse
import com.example.habby_app.data.remote.dto.UserUpdateRequest
import com.example.habby_app.data.remote.dto.ChangePasswordRequest

/**
 *
 * This function fetches the profile statistics of a specific user in the application.
 * GET request to the endpoint "api/users/stats/{userId}" using Retrofit,
 * retrieves a list of profile statistics from the backend, and returns it as a Response object containing a list of ProfileResponse.
 *
 */
interface PerfilApiService {

    /**
     *
     * This function retrieves the profile statistics for a given user.
     * It uses the @GET annotation to perform an HTTP GET request to "api/users/stats/{userId}".
     * It sends the userId as a path parameter and returns a Response object containing a list of ProfileResponse.
     *
     */

    @GET("api/users/stats/{userId}")
    //suspend fun getStats(@retrofit2.http.Path("userId") userId: Int): Response<List<ProfileResponse>>
    suspend fun getStats(@Path("userId") userId: Int): Response<List<ProfileResponse>>

    /**
     *
     * This function updates the user information in the application.
     * It sends a PUT request to the endpoint "api/users/edit/{id}" with a UserUpdateRequest in the body,
     * and receives a UserResponse from the server indicating the updated user information.
     *
     */
    @PUT("api/users/edit/{id}")
    suspend fun updateUser(
        @Path("id") userId: Int,
        @Body request: UserUpdateRequest
    ): Response<UserResponse>

    /**
     *
     * This function changes the password of a user in the application.
     * It sends a PATCH request to the endpoint "api/users/changepasswd/{id}" with a ChangePasswordRequest in the body,
     * and receives a Response<Void> from the server indicating the result of the password change operation.
     *
     */
    @PATCH("api/users/changepasswd/{id}")
    suspend fun changePassword(
        @Path("id") userId: Int,
        @Body request: ChangePasswordRequest
    ): Response<Void>
}

