package com.example.habby_app.presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.usecase.GetInventoryUseCase
import com.example.habby_app.Domain.usecase.InventoryResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * This function fetches and stores the Inventory data used for the UI
 */
@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val getInventoryUseCase: GetInventoryUseCase
) : ViewModel(){
    private val _inventoryResult = MutableStateFlow<InventoryResult?>(null)
    val inventoryResult: StateFlow<InventoryResult?> = _inventoryResult

    init {
        fetchInventory()
    }

    /**
     * This function fetches the inventory organized by categories.
     */
    fun fetchInventory() {
        viewModelScope.launch {
            val result = getInventoryUseCase()
            _inventoryResult.value = result
        }
    }
}