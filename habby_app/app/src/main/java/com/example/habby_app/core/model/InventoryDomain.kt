package com.example.habby_app.Domain.model

/**
 * Here is the defined the data for the InventoryDomain
 */
data class InventoryDomain (
    val idInventory: Int,
    val idUser: Int,
    val idItem: Int,
    val quantity: Int,
    val status: Int,
    val itemName: String,
    val category: String,
    val imgName: String,
    val imageUrl: String
)