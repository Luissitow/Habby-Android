package com.example.habby_app.views.store.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.habby_app.presentation.ViewModel.PurchaseUiState
import com.example.habby_app.presentation.ViewModel.StoreViewModel
import com.example.habby_app.presentation.ViewModel.ProfileViewModel
import com.example.habby_app.Domain.ProfileDomain

@Composable
fun StoreContent(
    navController: NavController,
    viewModel: StoreViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel(), // Already added
    onNavigateToInventory: () -> Unit
) {
    val storeResult by viewModel.storeResult.collectAsState()
    val purchaseState by viewModel.purchaseState.collectAsState()
    val stats by profileViewModel.stats.collectAsState() // Use stats from ProfileViewModel

    var showConfirmDialog by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf<Sextuple<Int, String, Int, String, String, Boolean>?>(null) }
    // id, name, price, imageUrl, category, alreadyPurchased

    val allItems = remember(storeResult) {
        val available = storeResult?.available?.map { it to false } ?: emptyList()
        val purchased = storeResult?.purchased?.map { it to true } ?: emptyList()
        (available + purchased)
    }

    val itemsByCategory = allItems.groupBy { it.first.category }

    // Manejar estados de compra
    when (purchaseState) {
        is PurchaseUiState.Loading -> {
            LoadingDialog()
        }
        is PurchaseUiState.Success -> {
            val state = purchaseState as PurchaseUiState.Success
            PurchaseSuccessDialog(
                itemName = state.itemName,
                newBalance = state.newBalance,
                onDismiss = {
                    viewModel.resetPurchaseState()
                },
                onGoToInventory = {
                    viewModel.resetPurchaseState()
                    onNavigateToInventory()
                }
            )
        }
        is PurchaseUiState.InsufficientFunds -> {
            val state = purchaseState as PurchaseUiState.InsufficientFunds
            InsufficientFundsDialog(
                stats = stats, // Pass stats object
                itemPrice = state.itemPrice,
                onDismiss = { viewModel.resetPurchaseState() }
            )
        }
        is PurchaseUiState.AlreadyPurchased -> {
            AlreadyPurchasedDialog(
                itemName = selectedItem?.second ?: "this item",
                onDismiss = {
                    viewModel.resetPurchaseState()
                    selectedItem = null
                }
            )
        }
        is PurchaseUiState.Error -> {
            viewModel.resetPurchaseState()
        }
        else -> { /* Idle state */ }
    }

    // Diálogo de confirmación
    if (showConfirmDialog && selectedItem != null) {
        ConfirmPurchaseDialog(
            itemName = selectedItem!!.second,
            itemPrice = selectedItem!!.third,
            itemImageUrl = selectedItem!!.fourth,
            itemCategory = selectedItem!!.fifth,
            currentBalance = stats.firstOrNull()?.coins ?: 0, // Use latest coins from stats
            onDismiss = {
                showConfirmDialog = false
                selectedItem = null
            },
            onConfirm = {
                viewModel.purchaseItem(
                    itemId = selectedItem!!.first,
                    itemName = selectedItem!!.second,
                    itemPrice = selectedItem!!.third,
                    currentCoins = stats.firstOrNull()?.coins ?: 0  // Pasar las monedas actuales
                )
                showConfirmDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        items(itemsByCategory.entries.toList()) { (category, items) ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = category,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items) { (item, purchased) ->
                            StoreItemCard(
                                item = item,
                                purchased = purchased,
                                modifier = Modifier
                                    .fillParentMaxWidth(0.5f)
                                    .height(250.dp)
                            ) {
                                if (!purchased) {
                                    selectedItem = Sextuple(
                                        item.idItem,
                                        item.name,
                                        item.price,
                                        item.imageUrl,
                                        item.category,
                                        item.alreadyPurchased
                                    )
                                    showConfirmDialog = true
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper data class para manejar 6 valores
private data class Sextuple<A, B, C, D, E, F>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
    val sixth: F
)