package com.example.habby_app.data.repository

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton
import com.example.habby_app.Domain.HomeDomain
import com.example.habby_app.Domain.ItemDomain
import com.example.habby_app.data.remote.api.HomeApiService
import com.example.habby_app.data.remote.dto.UseItemRequest

/**
 * This suspended function calls the function of getUser() from AuthManager,
 * to obtain the user logged in, then calls the function getTreeLevel(idUser)
 * from the HomeApiService.
 *
 * After having a successful response maps the response to assign the values
 * in the HomeDomain layer.
 */
@Singleton
class HomeRepository @Inject constructor(
    private val apiService: HomeApiService,
    private val authManager: AuthManager
) {
    suspend fun getTreeLevel(): List<HomeDomain>{
        return try {
            // Get the logged user
            val user = authManager.getUser()
            val idUser = user?.id ?: throw IllegalStateException("No user logged in")
            Log.d("HomeRepo", "Logged user: ${user?.id} ${user?.name}")

            // Uses api function to get the data from the logged user
            val response = apiService.getTreeLevel(idUser)
            Log.d("HomeRepo", "Response: ${response.code()} ${response.body()}")

            if (response.isSuccessful) {
                // Success case, maps response to the Domain layer.
                response.body()?.map { it.toDomain() } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            // Error case, returns an empty list
            Log.e("HomeRepo", "Error obtaining tree data", e)
            emptyList()
        }
    }
    /**
     * Suspended function that attempts to get the logged-in user's active item.
     *
     * Makes an API call to get the [ItemResponse] and, if successful, maps it
     * to an [ItemDomain] domain object wrapped in a list to ensure consistency
     * with the return type.
     *
     * @return A [List] containing a single [ItemDomain] if the fetch and mapping are successful.
     * Returns an empty list ([emptyList]) if there is no logged-in user,
     * the API call fails, or the response is empty.
     * @throws IllegalStateException if the logged-in user cannot be fetched via [authManager].
     */
    suspend fun getItem(): List<ItemDomain>{
        return try {
            val user = authManager.getUser()
            val idUser = user?.id ?: throw IllegalStateException("No hay usuario loggeado")
            Log.d("HomeRepo", "Usuario loggeado: ${user?.id} ${user?.name}")

            val item = apiService.getItem(idUser) // Devuelve Response<ItemResponse>
            Log.d("ItemRepo", "Response Item: ${item.code()} ${item.body()}")

            if (item.isSuccessful) {
                // Si es exitoso, mapeamos el único ItemResponse a ItemDomain, y lo envolvemos en una lista.
                item.body()?.let {
                    listOf(it.toDomain()) // <--- CORRECCIÓN CLAVE
                } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("HomeRepo", "Error obteniendo info del item", e) // Cambié el mensaje de error
            emptyList()
        }
    }

    /**
     * In the app this function is used to equip or use an item for the logged-in user.
     *
     * In the code this function works with the JSON body of the request
     *  and return a boolean, indicating whether the item was successfully used.
     * works with:
     *
     * idItem -> The ID of the item to be used
     */
    suspend fun useItem(idItem: Int): Boolean {
        return try {
            val user = authManager.getUser()
            val idUser = user?.id ?: throw IllegalStateException("No hay usuario loggeado")
            Log.d("HomeRepo", "Usando item: usuario=$idUser, item=$idItem")
            
            val request = UseItemRequest(IDUser = idUser, IDItem = idItem)
            val response = apiService.useItem(request)
            Log.d("HomeRepo", "Response useItem: ${response.code()}")
            
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("HomeRepo", "Error usando item", e)
            false
        }
    }

    /**
     * In the app this function is used to remove or unequip the active item for the logged-in user.
     *
     * In the code this function works with the JSON body of the request
     *  and return a boolean, indicating whether the item was successfully removed.
     * works with:
     *
     * idItem -> The ID of the item to be removed (0 indicates no item)
     */
    suspend fun removeActiveItem(): Boolean {
        return try {
            val user = authManager.getUser()
            val idUser = user?.id ?: throw IllegalStateException("No hay usuario loggeado")
            Log.d("HomeRepo", "Removiendo item activo: usuario=$idUser")
            
            // Usar IDItem = 0 para indicar "desequipar item"
            val request = UseItemRequest(IDUser = idUser, IDItem = 0)
            val response = apiService.useItem(request)
            Log.d("HomeRepo", "Response removeItem: ${response.code()}")
            
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("HomeRepo", "Error removiendo item activo", e)
            false
        }
    }
}
