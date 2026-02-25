package com.example.habby_app.Domain.usecase

import com.example.habby_app.Domain.model.InventoryDomain
import com.example.habby_app.Domain.repository.InventoryRepository
import javax.inject.Inject
import android.util.Log


data class InventoryResult(
    val categoryList: Map<String,List<InventoryDomain>>
)

/**
 * The use case is used to receive and organize the items by category
 * returning the InventoryResult.
 */
class GetInventoryUseCase @Inject constructor(
    private val repository: InventoryRepository
) {
    suspend operator fun invoke(): InventoryResult{
        val inventory = repository.getInventory()

        val categoryList = inventory.groupBy {it.category}
        Log.d("InventoryResult", "CategoryList: $categoryList" )
        return InventoryResult(categoryList= categoryList)

    }
}


