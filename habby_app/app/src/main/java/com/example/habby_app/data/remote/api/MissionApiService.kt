package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.CompleteMissionRequest
import com.example.habby_app.data.remote.dto.CompleteMissionResponse
import com.example.habby_app.data.remote.dto.MissionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 *
 * in this function Fetches the list of missions assigned to a specific user in the application.
 * GET request to the endpoint "api/missions/{userId}" using Retrofit,
 * retrieves a list of missions from the backend, and returns it as a Response object containing a list of MissionResponse.
 *
 */
interface MissionApiService {

    /**
     *
     * in this function Retrieves all missions for a given user.
     *  @GET annotation to perform an HTTP GET request to "api/missions/{userId}".
     * It sends the userId as a path parameter and returns a Response object containing a list of MissionResponse.
     *
     */
    @GET("api/missions/{userId}")
    suspend fun getMissions(@retrofit2.http.Path("userId") userId: Int): Response<List<MissionResponse>>

    /**
     *
     * in this function: Marks a mission as completed in the application.
     * Sends a POST request to the endpoint "api/missions/complete" with a CompleteMissionRequest in the body,
     * and receives a CompleteMissionResponse from the server indicating the result of the completion.
     *
     */
    @POST("api/missions/complete")
    suspend fun completeMission(@Body request: CompleteMissionRequest): Response<CompleteMissionResponse>
}