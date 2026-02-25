package com.example.habby_app.data.repository

import android.util.Log
import com.example.habby_app.Domain.model.StoreDomain
import com.example.habby_app.Domain.repository.PurchaseResult
import com.example.habby_app.Domain.repository.StoreRepository
import com.example.habby_app.Domain.repository.UserRepository
import com.example.habby_app.data.remote.api.StoreApiService
import com.example.habby_app.data.remote.dto.PurchaseItemRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
// Inject dependencies
class StoreRepositoryImpl @Inject constructor(
    private val authManager: AuthManager,
    private val userRepository: UserRepository,
    private val apiService: StoreApiService
): StoreRepository {

    /**
     * Gets the list of items from the API and maps them to the domain model.
     * return A list of StoreDomain objects representing the items.
     * throws Exception if there is an error during the API call.
     */
    override suspend fun getStore(): List<StoreDomain> {
        return try {
            // Get the user ID
            val user = authManager.getUser()
            val userId = user?.id ?: throw IllegalStateException("No hay usuario loggeado")


            // Calls the API to get the list of items
            val response = apiService.getItems(userId)

            Log.d("ItemsStore", "Response: ${response.code()} ${response.body()}")

            if (response.isSuccessful) {
                // This object extracts the response from the API call
                val apiResponse = response.body()


                if (apiResponse != null && apiResponse.success) {
                    // Extract the data from the response and map it to the domain model
                    apiResponse.data.map { it.toDomain() }
                } else {
                    emptyList()
                }
            } else {
                // Handle error cases
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Log.e("ItemsStore", "Error en la petición: ${e.message}") // Puedes añadir esto
            emptyList()
        }
    }

    override suspend fun purchaseItem(
        userId: Int,
        itemId: Int,
        itemName: String,
        itemPrice: Int
    ): PurchaseResult {
        return try {
            val user = authManager.getUser()
            if (user == null) {
                return PurchaseResult.Error("User not logged in")
            }

            val currentBalance = user.coins

            // Verificar saldo antes de hacer la petición
            if (currentBalance < itemPrice) {
                return PurchaseResult.InsufficientFunds(
                    currentBalance = currentBalance,
                    itemPrice = itemPrice
                )
            }

            val request = PurchaseItemRequest(idUser = userId, idItem = itemId)
            val response = apiService.purchaseItem(request)

            Log.d("PurchaseItem", "Response: ${response.code()} - ${response.body()}")

            when {
                response.isSuccessful -> {
                    val purchaseResponse = response.body()

                    if (purchaseResponse != null && purchaseResponse.success) {
                        val data = purchaseResponse.data
                        if (data != null) {
                            // Calcular y actualizar el nuevo balance usando UserRepository
                            val newBalance = currentBalance - itemPrice
                            val updated = userRepository.updateUserCoins(newBalance)

                            if (updated) {
                                PurchaseResult.Success(
                                    itemName = itemName,
                                    transactionId = data.idUserShop
                                )
                            } else {
                                PurchaseResult.Error("Failed to update user balance")
                            }
                        } else {
                            PurchaseResult.Error("Invalid response data")
                        }
                    } else {
                        // Detectar si el mensaje indica que ya está comprado
                        val errorMessage = purchaseResponse?.message ?: "Unknown error"
                        if (errorMessage.contains("already", ignoreCase = true) ||
                            errorMessage.contains("duplicate", ignoreCase = true)) {
                            PurchaseResult.AlreadyPurchased
                        } else {
                            PurchaseResult.Error(errorMessage)
                        }
                    }
                }
                response.code() == 400 -> {
                    // Revisar el mensaje
                    val errorBody = response.errorBody()?.string()
                    Log.e("PurchaseItem", "Error 400: $errorBody")

                    // Si contiene "already" o similar, marcar como ya comprado
                    if (errorBody?.contains("already", ignoreCase = true) == true) {
                        PurchaseResult.AlreadyPurchased
                    } else {
                        PurchaseResult.InsufficientFunds(
                            currentBalance = currentBalance,
                            itemPrice = itemPrice
                        )
                    }
                }
                response.code() == 409 -> {
                    // Item ya comprado
                    PurchaseResult.AlreadyPurchased
                }
                response.code() == 500 -> {
                    // Backend retorna 500 para items duplicados
                    val purchaseResponse = response.body()
                    val errorMessage = purchaseResponse?.message ?: ""

                    Log.e("PurchaseItem", "Error 500: $errorMessage")

                    // Si el mensaje es "Error purchasing item", verificar si es duplicado
                    if (errorMessage.contains("Error purchasing item", ignoreCase = true)) {
                        // Verificar si el item ya está en la tienda como comprado
                        val storeItems = getStore()
                        val itemAlreadyPurchased = storeItems.find {
                            it.idItem == itemId && it.alreadyPurchased
                        }

                        if (itemAlreadyPurchased != null) {
                            // El item ya está marcado como comprado
                            Log.d("PurchaseItem", "Item $itemId already purchased (verified via store)")
                            PurchaseResult.AlreadyPurchased
                        } else {
                            // Es otro tipo de error 500
                            PurchaseResult.Error("Server error: $errorMessage")
                        }
                    } else {
                        // Otro tipo de error 500
                        PurchaseResult.Error("Server error: $errorMessage")
                    }
                }
                else -> {
                    PurchaseResult.Error("HTTP Error: ${response.code()}")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("PurchaseItem", "Error: ${e.message}")
            PurchaseResult.Error(e.message ?: "Network error")
        }
    }
}