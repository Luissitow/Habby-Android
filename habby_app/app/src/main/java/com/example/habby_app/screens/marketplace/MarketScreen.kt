package com.example.habby_app.views.store

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.habby_app.presentation.ViewModel.StoreViewModel
import com.example.habby_app.presentation.ViewModel.InventoryViewModel
import com.example.habby_app.presentation.ViewModel.HomeViewModel
import com.example.habby_app.presentation.ViewModel.ProfileViewModel
import com.example.habby_app.views.home.components.BottomNavBar
import com.example.habby_app.views.missions.components.TopNavigationBar
import com.example.habby_app.views.store.components.ButtonTabs
import com.example.habby_app.views.store.components.InventoryTab
import com.example.habby_app.views.store.components.StoreContent

@Composable
fun StoreScreen(
    navController: NavController,
    viewModel: StoreViewModel = hiltViewModel(),
    viewModelI: InventoryViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {},
    profileViewModel: ProfileViewModel = hiltViewModel(), // Add ProfileViewModel
    initialTab: Int = 0
) {
    var selectedTabIndex by remember { mutableStateOf(initialTab) }
    val tabs = listOf("Shop", "Inventory")

    val stats by profileViewModel.stats.collectAsState()

    Scaffold(
        topBar = { TopNavigationBar(navController = navController, stats = stats.firstOrNull()) },
        bottomBar = {
            BottomNavBar(
                selectedTab = "shop",
                onclickQuizzes = onclickQuizzes,
                onclickMissions = onclickMissions,
                onclickHome = onclickHome,
                onclickShop = onclickShop,
                onclickLeaderboard = onclickLeaderboard
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ButtonTabs(
                selectedTabIndex = selectedTabIndex,
                tabs = tabs,
                onTabSelected = { selectedTabIndex = it }
            )

            when (selectedTabIndex) {
                0 -> StoreContent(
                    navController = navController,
                    viewModel = viewModel,
                    profileViewModel = profileViewModel,
                    onNavigateToInventory = {
                        viewModelI.fetchInventory()
                        selectedTabIndex = 1
                    }
                )
                1 -> InventoryTab(
                    navController = navController,
                    viewModel = viewModelI,
                    homeViewModel = homeViewModel,
                )
            }
        }
    }
}