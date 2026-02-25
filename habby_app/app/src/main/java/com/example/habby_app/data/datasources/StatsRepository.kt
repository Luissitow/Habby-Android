package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.Domain.StatsDomain
import com.example.habby_app.data.remote.api.StatsApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepository @Inject constructor(
    private val apiService: StatsApiService,
    private val authManager: AuthManager
) {
    companion object {
        private const val FIXED_USER_ID = 8
    }

    suspend fun getStats(): StatsDomain? {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No hay usuario loggeado")

            val response = apiService.getStats(userId)
            Log.d("StatsRepo", "Response: ${response.code()} ${response.body()}")

            if (response.isSuccessful) {
                response.body()?.toDomain()
            } else {
                Log.e("StatsRepo", "Error: ${response.code()}")
                null
            }
        } catch (e: Exception) {
            Log.e("StatsRepo", "Error obteniendo estadísticas", e)
            null
        }
    }
}