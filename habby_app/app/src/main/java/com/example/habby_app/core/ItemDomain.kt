package com.example.habby_app.Domain
/**
 * Domain class that represents the essential information of an item for use in the business layer
 *
 * This class decouples the business logic from the API data structure ([ItemResponse])
 *
 * itemStatus -> The status of the item or operation (e.g., "success")
 * itemUrl -> The URL to access the item resource (e.g., an image or video)
 * category -> The category to which the item belongs. It is optional and can be `null`
 * idItem -> The unique identifier of the item. It is optional and can be `null`
 */
data class ItemDomain (
    val itemStatus: String,
    val itemUrl: String,
    val category: String? = null,
    val idItem: Int? = null,
)
