package com.example.habby_app.views.Perfil

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.habby_app.views.home.components.BottomNavBar
import com.example.habby_app.Domain.ProfileDomain
import com.example.habby_app.presentation.ViewModel.ProfileViewModel
import com.example.habby_app.presentation.ViewModel.RewardProfileViewModel
import com.example.habby_app.presentation.ViewModel.StatsViewModel
import com.example.habby_app.views.Perfil.Components.MainInfo
import com.example.habby_app.views.Perfil.Components.Selector
import com.example.habby_app.views.Perfil.Components.StatsInfo
import com.example.habby_app.views.missions.components.CardSection
import com.example.habby_app.views.missions.components.DailyMision
import com.example.habby_app.views.missions.components.TopNavigationBar
import com.example.habby_app.views.Perfil.Components.TopNavigationBar
import com.example.habby_app.R


/**

This screen displays the user profile with personal information, statistics and navigation options in the habby app

PerfilScreen creates the main profile UI with user data, stats selector, and bottom navigation using Compose and ViewModels
*
 */

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PerfilScreen(
    navController: NavController,
    selectedNavTab: String = "home",
    viewModel: ProfileViewModel = hiltViewModel(),
    viewModel2: StatsViewModel = hiltViewModel(),
    viewModel3: RewardProfileViewModel = hiltViewModel(),
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {}
){
    // local UI tab state
    var selectedTab by remember { mutableStateOf(0) }

    // profile stats state
    val stats by viewModel.stats.collectAsState()

    // extra stats and rewards state
    val stats2 by viewModel2.stats.collectAsState()
    val stats3 by viewModel3.rewards.collectAsState()

    // loading flag
    val isLoading by viewModel.isLoading.collectAsState()

    // main scaffold with top and bottom bars
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,

        // Top bar with profile navigation and logout functionality
        topBar = {
            com.example.habby_app.views.Perfil.Components.TopNavigationBar(
                navController = navController,
                onLogout = {
                    viewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        },

        // Bottom navigation bar with app sections
        bottomBar = { BottomNavBar(
            selectedTab = selectedNavTab, // Use the tab that was passed as parameter
            onclickQuizzes = onclickQuizzes,
            onclickMissions = onclickMissions,
            onclickHome = onclickHome,
            onclickShop = onclickShop,
            onclickLeaderboard = onclickLeaderboard
        ) }
    ) {

        // Scrollable column with profile content
        LazyColumn (
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(it),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){

            // Display user profile information
            items(stats) { stat ->
                MainInfo(stat)
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Stats category selector tabs
            item {
                Selector(
                    selectedIndex = selectedTab,
                    onSelectedChange = { newIndex -> selectedTab = newIndex }
                )
            }

            // Display statistics based on selected tab
            item {
                stats2?.let { statsDomain ->
                    StatsInfo(selectedTab = selectedTab, stats = stats2, rewards = stats3)
                }
            }
        }
    }
}