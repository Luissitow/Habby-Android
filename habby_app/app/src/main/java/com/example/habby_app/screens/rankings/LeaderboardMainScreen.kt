package com.example.habby_app.views.Leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.Activities.DashboardActivity.components.BottomNavBar
import com.example.habby_app.presentation.ViewModel.LeaderboardViewModel
import com.example.habby_app.presentation.ViewModel.ProfileViewModel
import com.example.habby_app.views.Leaderboard.Components.ListScreen
import com.example.habby_app.views.Leaderboard.Components.PodiumComponent
import com.example.habby_app.views.Leaderboard.Components.SpacerItem
import com.example.habby_app.views.missions.components.TopNavigationBar


/**
 * in this function displays the leaderboard screen with podium and list of top users
 */
@Composable
fun LeaderBoardScreen(
    navController: NavController = rememberNavController(),
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {},
    viewModel: LeaderboardViewModel = hiltViewModel(),
    viewModel1: ProfileViewModel = hiltViewModel()
) {
    val leaders by viewModel.leaderboard.collectAsState()
    val stats by viewModel1.stats.collectAsState()
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        topBar = { TopNavigationBar(navController = navController, stats = stats.firstOrNull()) },
        bottomBar = {
            com.example.habby_app.views.home.components.BottomNavBar(
                selectedTab = "leaderboard",
                onclickQuizzes = onclickQuizzes,
                onclickMissions = onclickMissions,
                onclickHome = onclickHome,
                onclickShop = onclickShop,
                onclickLeaderboard = onclickLeaderboard
            )
        }
    ) { paddingValues ->
        /**
         * in this function renders the podium and list of users dynamically
         */
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            /** in this function adds spacing at the top of the list */
            item { Spacer(modifier = Modifier.height(16.dp)) }
            /** in this function displays the leaderboard title */
            item { LabelLeaderboardComponent() }
            /** in this function shows the top 3 users in the podium */
            item { PodiumComponent(leaders.getOrNull(0),
                secondPlace = leaders.getOrNull(1),
                thirdPlace = leaders.getOrNull(2)) }
            /** in this function adds spacing below the podium */
            item { Spacer(modifier = Modifier.height(8.dp)) }
            /** in this function adds a custom spacer item for layout separation */
            item { SpacerItem() }
            /** in this function iterates through the remaining leaderboard users and displays them */
            items(leaders.size) { index ->
                ListScreen(leaders[index], index + 1)
            }
        }
    }
}

/**
 * in this function displays the leaderboard title
 */
@Composable
fun LabelLeaderboardComponent() {
    Text(
        text = "Meet the Top 10!",
        modifier = Modifier.padding(horizontal = 64.dp),
        textAlign = TextAlign.Center,
        color = Color(0xFFBCC1CD)
    )
}
/**
 * in this function preview for the leaderboard screen
 */
@Preview(showBackground = true)
@Composable
fun DailyMissionsScreenPreview() {
    LeaderBoardScreen()
}
