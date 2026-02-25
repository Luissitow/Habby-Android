package com.example.habby_app.Domain.repository

import com.example.habby_app.Domain.model.InventoryDomain

/**
 * This function is used to initiate the call of the data for the Inventory.
 */
interface InventoryRepository {
    suspend fun getInventory(): List<InventoryDomain>
}