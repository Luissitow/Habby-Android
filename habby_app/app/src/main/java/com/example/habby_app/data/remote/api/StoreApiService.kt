package com.example.habby_app.data.remote.api
import com.example.habby_app.data.remote.dto.ApiResponse
import com.example.habby_app.data.remote.dto.PurchaseItemRequest
import com.example.habby_app.data.remote.dto.PurchaseItemResponse
import com.example.habby_app.data.remote.dto.StoreResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface StoreApiService {

    // Endpoint to get the list of items
    @GET("api/shop/{idUser}")
    suspend fun getItems(@Path("idUser") idUser: Int):Response<ApiResponse>

    @POST("api/shop/buy")
    suspend fun purchaseItem(@Body request: PurchaseItemRequest): Response<PurchaseItemResponse>
}
