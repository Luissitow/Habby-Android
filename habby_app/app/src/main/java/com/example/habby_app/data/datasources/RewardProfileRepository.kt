package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.ProfileRewardDomain
import com.example.habby_app.data.remote.api.MissionApiService
import com.example.habby_app.data.remote.api.ProfileRewardApiService
import com.example.habby_app.data.remote.dto.CompleteMissionRequest
import javax.inject.Inject
import javax.inject.Singleton


/**
 * in this function handles fetching profile rewards from the api
 */
@Singleton
class RewardProfileRepository @Inject constructor(
    private val apiService: ProfileRewardApiService,
    private val authManager: AuthManager
) {
    companion object {
        private const val FIXED_USER_ID = 8
    }

    /**
     * in this function gets rewards for the logged-in user and maps them to domain
     */
    suspend fun getRewards(): List<ProfileRewardDomain> {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No hay usuario loggeado")

            val response = apiService.getProfileRewards(userId)
            Log.d("ProfileRewardResponse", "Response: ${response.code()} ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.map { it.toDomain() } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("RewardRepo", "Error obteniendo rewards", e)
            emptyList()
        }
    }
}
