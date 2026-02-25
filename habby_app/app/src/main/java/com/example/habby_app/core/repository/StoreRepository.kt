package com.example.habby_app.Domain.repository

import com.example.habby_app.Domain.model.StoreDomain

sealed class PurchaseResult {
    data class Success(val itemName: String, val transactionId: Int) : PurchaseResult()
    data class InsufficientFunds(val currentBalance: Int, val itemPrice: Int) : PurchaseResult()
    object AlreadyPurchased : PurchaseResult()
    data class Error(val message: String) : PurchaseResult()
}

/**
 * This function is used to initiate the call of the data for the Store
 */
interface StoreRepository {
    // Function to get the list of items in the store
    suspend fun getStore(): List<StoreDomain>
    suspend fun purchaseItem(userId: Int, itemId: Int, itemName: String, itemPrice: Int): PurchaseResult
}