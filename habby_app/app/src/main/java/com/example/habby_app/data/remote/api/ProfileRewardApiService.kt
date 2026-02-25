package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.MissionResponse
import com.example.habby_app.data.remote.dto.ProfileRewardResponse
import retrofit2.Response
import retrofit2.http.GET

interface ProfileRewardApiService {

    /**
     * in this function gets all rewards for a specific user from the api
     */
    @GET("/api/users/rewards/{userId}")
    suspend fun getProfileRewards(@retrofit2.http.Path("userId") userId: Int): Response<List<ProfileRewardResponse>>
}