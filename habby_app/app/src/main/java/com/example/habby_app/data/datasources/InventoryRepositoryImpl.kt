package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.model.InventoryDomain
import com.example.habby_app.Domain.repository.InventoryRepository
import com.example.habby_app.data.remote.api.InventoryApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * This function uses getUser() from AuthManager to obtaind the userId,
 * then getting the data of the user using the Api getInventory(userId).
 */
@Singleton
class InventoryRepositoryImpl @Inject constructor(
    private val authManager: AuthManager,
    private val apiService: InventoryApiService
): InventoryRepository {

    override suspend fun getInventory(): List<InventoryDomain> {
        return try {
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No hay usuario loggeado")

            // La respuesta ahora es de tipo Response<ApiResponse>
            val response = apiService.getInventory(userId)

            Log.d("Inventory:", "Response: ${response.code()} ${response.body()}")

            if (response.isSuccessful) {
                val apiResponse = response.body()
                /**
                 * After obtaining a successful connection to the Api,
                 * if there is data available it is mapped to the InventoryDomain
                 * else it returns an emptyList()
                 */
                if (apiResponse != null && apiResponse.success) {
                    apiResponse.data.map { it.toDomain() }
                } else {
                    emptyList()
                }
            } else {

                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

}