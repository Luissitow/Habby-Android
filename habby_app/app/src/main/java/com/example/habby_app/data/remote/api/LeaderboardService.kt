package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.HomeResponse
import com.example.habby_app.data.remote.dto.LeaderboardResponse
import retrofit2.Response
import retrofit2.http.GET

interface LeaderboardService {
    /**
     * in this function fetches the leaderboard data from the api
     */
    @GET("api/users/leaderboard")
    suspend fun getLeaderboard(): List<LeaderboardResponse>

}