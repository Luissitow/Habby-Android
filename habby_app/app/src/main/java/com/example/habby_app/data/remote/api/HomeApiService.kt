package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.HomeResponse
import com.example.habby_app.data.remote.dto.ItemResponse
import com.example.habby_app.data.remote.dto.UseItemRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface HomeApiService {
    /**
     * This function fetches the data from the Api,
     * returning the data as a JSON then storing it in HomeResponse.
     */
    @GET("api/users/stats/{userId}")
    suspend fun getTreeLevel(@retrofit2.http.Path("userId") userId: Int): Response<List<HomeResponse>>

    /**
     * Gets the active or in-use item for a specific user.
     *
     * @param userId The user's unique identifier.
     * @return A Retrofit Response containing an ItemResponse if the request
     * is successful, or an error.
     */
    @GET("api/users/activeitem/{userId}")
    suspend fun getItem(@retrofit2.http.Path("userId") userId: Int): Response<ItemResponse>

    /**
     *
     * This function define the endpoint to use an item for a user.
     *
     * In the code this function works with the JSON body of the request 
     *
     */

    @POST("api/users/useitem")
    suspend fun useItem(@Body request: UseItemRequest): Response<Unit>
}