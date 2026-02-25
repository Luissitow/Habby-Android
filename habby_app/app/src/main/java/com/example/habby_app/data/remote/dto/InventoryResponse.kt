package com.example.habby_app.data.remote.dto


import com.example.habby_app.Domain.model.InventoryDomain
import com.google.gson.annotations.SerializedName

/**
 * This function turns the received JSON from the Api to variables.
 */
data class InventoryResponse (
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: List<InventoryDTO>
)

data class InventoryDTO (
    @SerializedName("IDInventory")
    val idInventory: Int,

    @SerializedName("IDUser")
    val idUser: Int,

    @SerializedName("IDItem")
    val idItem: Int,

    @SerializedName("Quantity")
    val quantity: Int,

    @SerializedName("status")
    val status: Int,

    @SerializedName("item_name")
    val itemName: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("image_name")
    val imgName: String,

    @SerializedName("imageUrl")
    val imageUrl: String
)
// This function assigns the received value to the InventoryDomain
{
    fun toDomain() = InventoryDomain (
        idInventory = idInventory,
        idUser = idUser,
        idItem = idItem,
        quantity = quantity,
        status = status,
        itemName = itemName,
        category = category,
        imgName = imgName,
        imageUrl = imageUrl
    )
}