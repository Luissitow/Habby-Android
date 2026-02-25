package com.example.habby_app.data.repository

import com.example.habby_app.Domain.LeaderBoardDomain
import com.example.habby_app.data.remote.api.HomeApiService
import com.example.habby_app.data.remote.api.LeaderboardService
import com.example.habby_app.data.remote.dto.toDomain
import javax.inject.Inject


/**
 * in this function handles fetching leaderboard data from the api
 */
class LeaderboardRepository @Inject constructor(
    private val apiService: LeaderboardService,
) {
    /**
     * in this function gets leaderboard and maps each item to domain model
     */
    suspend fun getLeaderboard(): List<LeaderBoardDomain>{
        val response = apiService.getLeaderboard()
        return response.map { it.toDomain() }
    }
}