package com.example.habby_app.data.remote.dto

import com.example.habby_app.Domain.model.StoreDomain
import com.google.gson.annotations.SerializedName

/**
 * Class that represents de API response
 */
data class ApiResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: List<StoreResponseDto>
)

/**
 * Class that represents the data of each item
 * Data class that encapsulates information about an item in the store
 */
data class StoreResponseDto(
    @SerializedName("IDItem")
    val idItem: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("state")
    val state: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("price")
    val price: Int,

    @SerializedName("image_name")
    val imageName: String,

    @SerializedName("alreadyPurchased")
    val alreadyPurchased: Int,

    @SerializedName("imageUrl")
    val imageUrl: String
){
    /**
     * Function to convert the API response to a domain model
     */
    fun toDomain() = StoreDomain(
        idItem = idItem,
        name = name,
        state = state == "1",
        category = category,
        price = price,
        imageName = imageName,
        alreadyPurchased = alreadyPurchased != 0,
        imageUrl = imageUrl
    )
}
