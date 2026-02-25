package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.MissionDomain
import com.example.habby_app.data.remote.api.MissionApiService
import com.example.habby_app.data.remote.dto.CompleteMissionRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionRepository @Inject constructor(
    private val apiService: MissionApiService,
    private val authManager: AuthManager
) {
    companion object{
        private const val FIXED_USER_ID = 8
    }
    suspend fun getMissions(): List<MissionDomain> {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No hay usuario loggeado")

            val response = apiService.getMissions(userId)
            Log.d("MissionRepo", "Response: ${response.code()} ${response.body()}")
            if (response.isSuccessful) {
                response.body()?.map { it.toDomain() } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("MissionRepo", "Error obteniendo misiones", e)
            emptyList()
        }
    }

    /**
     *
     * Use the endpoint "api/missions/complete" to update the mission status
     *
     * missionId Obtains the mission ID
     * returns the result of the petition, can be success or failure
     */

    suspend fun completeMission(missionId: Int): Result<String> {
        return try {

            //Use getUser to get user data from the cache
            val user = authManager.getUser()

            //Obtains the ID form getUser
            val userId = user?.id ?: throw IllegalStateException("No hay usuario loggeado")

            //Creates a CompleteMissionRequest variable with the mission and user ID
            val request = CompleteMissionRequest(
                idMission = missionId,
                idUser = userId
            )

            Log.d("MissionRepo", "Completing mission: $request")

            //Gets the response from the API service and gets an object CompleteMissionResponse
            val response = apiService.completeMission(request)

            //If the response is successful, sends the body that the mission was completed
            if (response.isSuccessful) {
                val body = response.body()
                Log.d("MissionRepo", "Mission completed successfully: ${body?.message}")
                Result.success(body?.message ?: "Misión completada exitosamente")

            //Else, return error message
            } else {
                Log.e("MissionRepo", "Error completing mission: ${response.code()} ${response.errorBody()?.string()}")
                Result.failure(Exception("Error al completar la misión: ${response.code()}"))
            }
            //In case of any error, return the error body.
        } catch (e: Exception) {
            Log.e("MissionRepo", "Exception completing mission", e)
            Result.failure(e)
        }
    }
}