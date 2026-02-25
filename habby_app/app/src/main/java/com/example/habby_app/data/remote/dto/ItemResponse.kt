package com.example.habby_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.example.habby_app.Domain.HomeDomain
import com.example.habby_app.Domain.ItemDomain
/**
 * Represents the response from the API when requesting information about an active item
 * This class is used for deserializing the JSON response from Retrofit
 *
 * itemStatus -> Is the status of the item request
 * itemData -> Contains the detailed information of the requested item.
 */
data class ItemResponse (
    @SerializedName("success")
    val itemStatus: String,

    @SerializedName("data")
    val itemData: ItemPayload,

    ) {
    /**
     * Contain the payload data of the item from the API response
     *
     * In the code this class works with the JSON body of the response
     * itemUrl -> The URL to access the item resource
     * idItem -> The unique identifier of the item. It is optional and can be `null`
     */
    data class ItemPayload(
        @SerializedName("signedUrl") val itemUrl: String,
        @SerializedName("idItem") val idItem: Int? = null, 
    )
    /**
     * Converts the data layer object ItemResponse to a domain layer object ItemDomain
     *
     * This method follows the mapping pattern to decouple API logic from business logic
     *
     * return An ItemDomain object ready to be used by the business layer
     */
    fun toDomain() = ItemDomain(
        itemStatus = itemStatus,
        itemUrl = itemData.itemUrl,
        idItem = itemData.idItem,
    )
}






