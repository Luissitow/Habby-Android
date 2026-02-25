package com.example.habby_app.data.remote.api

import com.example.habby_app.data.remote.dto.InventoryResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.Response

/**
 * This function fetches a list of Items purchased by the user,
 * it retrieves a list from the backend and returns it as Response of InventoryResponse.
 */
interface InventoryApiService {
    @GET("api/users/inventory/{idUser}")
    suspend fun getInventory(@Path("idUser") idUser: Int): Response<InventoryResponse>
}