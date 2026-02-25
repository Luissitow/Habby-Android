package com.example.habby_app.Domain.usecase

import com.example.habby_app.Domain.repository.PurchaseResult
import com.example.habby_app.Domain.repository.StoreRepository
import javax.inject.Inject

class PurchaseItemUseCase @Inject constructor(
    private val repository: StoreRepository
) {
    suspend operator fun invoke(
        userId: Int,
        itemId: Int,
        itemName: String,
        itemPrice: Int
    ): PurchaseResult {
        return repository.purchaseItem(userId, itemId, itemName, itemPrice)
    }
}