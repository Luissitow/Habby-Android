package com.example.habby_app.views.store.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.Alignment
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import androidx.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.example.habby_app.presentation.ViewModel.InventoryViewModel
import com.example.habby_app.presentation.ViewModel.HomeViewModel
import com.example.habby_app.views.missions.components.TopNavigationBar

@Composable
fun InventoryTab(
    navController: NavController,
    viewModel: InventoryViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val inventoryResult by viewModel.inventoryResult.collectAsState()
    val activeItem by homeViewModel.activeItem.collectAsState()
    val notificationMessage by homeViewModel.notificationMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTabIndex by remember { mutableStateOf(0) }

    val tabs = inventoryResult?.categoryList?.keys?.toList() ?: emptyList()

    LaunchedEffect(notificationMessage) {
        notificationMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            homeViewModel.clearNotificationMessage()
        }
    }
    // Shows empty page message if the user has no items purchased.
    if (tabs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            InventoryEmpty(
                message = "No items available",
                modifier = Modifier.align(Alignment.Center),
            )
        }
        return
    }

    val selectedCategory = tabs[selectedTabIndex]
    val items = inventoryResult?.categoryList?.get(selectedCategory) ?: emptyList()

    var selectedItem by remember(selectedCategory) { mutableStateOf(items.firstOrNull()) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Imagen grande del item seleccionado
            selectedItem?.let { item ->
                Image(
                    painter = rememberAsyncImagePainter(item.imageUrl),
                    contentDescription = "Imagen del item ${item.itemName}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .padding(horizontal = 32.dp),
                    alignment = Alignment.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Creates a tab for each existing category
            ButtonTabs(
                selectedTabIndex = selectedTabIndex,
                tabs = tabs,
                onTabSelected = { selectedTabIndex = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items) { item ->
                    val isItemActive = item.status == 1
                    
                    InventoryCard(
                        item = item,
                        selected = (item == selectedItem),
                        isActive = isItemActive,
                        modifier = Modifier
                            .width(120.dp)
                            .height(200.dp), // Aumenté la altura para dar más espacio al botón
                        onClick = {
                            selectedItem = item
                        },
                        onUseItem = {
                            homeViewModel.equipItem(item.idItem)
                        },
                        onRemoveItem = {
                            homeViewModel.removeActiveItem()
                        }
                    )
                }
            }
        }
    }
    
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
            snackbar = { snackbarData ->
                Snackbar(
                    snackbarData = snackbarData,
                    containerColor = Color(0xFF4CAF50),
                    contentColor = Color.White
                )
            }
        )
    }
}
