package com.example.habby_app.Domain.usecase

import com.example.habby_app.Domain.model.StoreDomain
import com.example.habby_app.Domain.repository.StoreRepository
import javax.inject.Inject


// Class that represents purchased and avilable items
data class StoreResult(
    val purchased: List<StoreDomain>,
    val available: List<StoreDomain>
)

/**
 * Use case to get the store items
 * This usecase encapsulates the business logic for the store items
 * filtering them into purchased and available lists.
 */
class GetStoreUseCase @Inject constructor(
    private val repository: StoreRepository
) {
    // Operator function to invoke the use case
    suspend operator fun invoke(): StoreResult {
        // Calls the repository to get the store items
        val items = repository.getStore()
        // Filters the items into purchased and available lists
        val purchased = items.filter { it.alreadyPurchased }
        val available = items.filter { !it.alreadyPurchased }
        // Returns the results
        return StoreResult(purchased = purchased, available = available)
    }
}
