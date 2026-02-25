package com.example.habby_app.presentation.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.repository.PurchaseResult
import com.example.habby_app.Domain.usecase.GetStoreUseCase
import com.example.habby_app.Domain.usecase.PurchaseItemUseCase
import com.example.habby_app.Domain.usecase.StoreResult
import com.example.habby_app.data.repository.AuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// UI state for the purchase
sealed class PurchaseUiState {
    object Idle : PurchaseUiState()
    object Loading : PurchaseUiState()
    data class Success(val itemName: String, val newBalance: Int) : PurchaseUiState()
    data class InsufficientFunds(val currentBalance: Int, val itemPrice: Int) : PurchaseUiState()
    object AlreadyPurchased : PurchaseUiState()
    data class Error(val message: String) : PurchaseUiState()
}

/**
 * View model for the store
 * Injects 2 use cases:
 * - GetStoreUseCase: gets the store items
 * - PurchaseItemUseCase: purchases an item
 */
@HiltViewModel
class StoreViewModel @Inject constructor(
    // Use cases
    private val getStoreUseCase: GetStoreUseCase,
    private val purchaseItemUseCase: PurchaseItemUseCase,
    private val authManager: AuthManager
) : ViewModel() {

    private val _storeResult = MutableStateFlow<StoreResult?>(null)
    // State flow for the store result
    val storeResult: StateFlow<StoreResult?> = _storeResult

    // State flow for the purchase state
    private val _purchaseState = MutableStateFlow<PurchaseUiState>(PurchaseUiState.Idle)
    val purchaseState: StateFlow<PurchaseUiState> = _purchaseState

    // State flow for the user coins
    private val _userCoins = MutableStateFlow(0)
    val userCoins: StateFlow<Int> = _userCoins

    init {
        fetchStore()
        loadUserCoins()
    }

    /**
     * Function to get the store
     * Calls the use case to get the store items
     */
    fun fetchStore() {
        viewModelScope.launch {
            Log.d("StoreViewModel", "Fetching store...")
            val result = getStoreUseCase()
            _storeResult.value = result
            Log.d("StoreViewModel", "Store fetched - Available: ${result.available.size}, Purchased: ${result.purchased.size}")
        }
    }

    /**
     * Function to load the users coins
     * Calls the authmanager to get the users coins in cache
     */
    private fun loadUserCoins() {
        viewModelScope.launch {
            val user = authManager.getUser()
            _userCoins.value = user?.coins ?: 0
        }
    }

    /**
     * Function to purchase an item
     * Calls the use case to purchase the item
     */
    fun purchaseItem(itemId: Int, itemName: String, itemPrice: Int, currentCoins: Int) {
        viewModelScope.launch {
            _purchaseState.value = PurchaseUiState.Loading

            val user = authManager.getUser()
            if (user == null) {
                _purchaseState.value = PurchaseUiState.Error("User not logged in")
                return@launch
            }

            // Validación en el frontend antes de enviar al backend
            if (currentCoins < itemPrice) {
                _purchaseState.value = PurchaseUiState.InsufficientFunds(
                    currentBalance = currentCoins,
                    itemPrice = itemPrice
                )
                return@launch
            }

            // update coins cache
            authManager.updateUserCoins(currentCoins)

            when (val result = purchaseItemUseCase(user.id, itemId, itemName, itemPrice)) {
                is PurchaseResult.Success -> {
                    val newBalance = currentCoins - itemPrice
                    // update the user coins with the new balance
                    authManager.updateUserCoins(newBalance)
                    _purchaseState.value = PurchaseUiState.Success(
                        itemName = result.itemName,
                        newBalance = newBalance
                    )
                    fetchStore()
                }
                is PurchaseResult.InsufficientFunds -> {
                    _purchaseState.value = PurchaseUiState.InsufficientFunds(
                        currentBalance = currentCoins,
                        itemPrice = itemPrice
                    )
                }
                is PurchaseResult.AlreadyPurchased -> {
                    _purchaseState.value = PurchaseUiState.AlreadyPurchased
                    fetchStore()
                }
                is PurchaseResult.Error -> {
                    _purchaseState.value = PurchaseUiState.Error(result.message)
                }
            }
        }
    }

    /**
     * Function to reset the purchased state
     */
    fun resetPurchaseState() {
        _purchaseState.value = PurchaseUiState.Idle
    }
}