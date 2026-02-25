package com.example.habby_app.views.missions



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habby_app.views.missions.components.CardSection
import com.example.habby_app.views.missions.components.DailyMision
import com.example.habby_app.views.missions.components.TopNavigationBar
import com.example.habby_app.views.home.components.BottomNavBar
import com.example.habby_app.presentation.ViewModel.MissionViewModel.MissionViewModel
import com.example.habby_app.views.missions.components.MissionsScreenSkeleton
import androidx.navigation.NavController
import com.example.habby_app.presentation.ViewModel.ProfileViewModel
import com.example.habby_app.views.missions.components.RefreshMissions

/**
 *
 *
 * Screen of Daily Missions
 *
 *  viewModel, Provides the data of the mission and its actions
 *  viewModel1, Provides user data
 *  navController, Give an installation of NAVController to browse
 *  onMissionClick, execute an action click on Missions
 *  onclickQuizzes, execute an action click on Quizzes
 *  onclickMissions, execute an action click on Missions
 *  onclickHome, execute an action click on Home
 *  onclickShop, execute an action click on Shop
 *  onclickLeaderboard, execute an action click on Leaderboard
 *
 */

@Composable
fun DailyMissionsScreen(
    modifier: Modifier = Modifier,
    viewModel: MissionViewModel = hiltViewModel(),
    viewModel1: ProfileViewModel = hiltViewModel(),
    navController: NavController,
    onMissionClick: () -> Unit = {},
    onclickQuizzes: () -> Unit = {},
    onclickMissions: () -> Unit = {},
    onclickHome: () -> Unit = {},
    onclickShop: () -> Unit = {},
    onclickLeaderboard: () -> Unit = {}
) {
    val missions by viewModel.missions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val stats by viewModel1.stats.collectAsState()

    println("Misiones cargadas: $missions")
    //println("rolon es gay")

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        topBar = { TopNavigationBar(navController = navController, stats = stats.firstOrNull()) },
        bottomBar = { BottomNavBar(
            selectedTab = "missions",
            onclickQuizzes = onclickQuizzes, 
            onclickMissions = onclickMissions, 
            onclickHome = onclickHome, 
            onclickShop = onclickShop, 
            onclickLeaderboard = onclickLeaderboard
        ) }
    ) { paddingValues ->

        if (isLoading) {
            // Reemplazamos CircularProgressIndicator por el skeleton
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White)
            ) {
                item {
                    MissionsScreenSkeleton()
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(16.dp)) }

                //Contains the daily mission component. If there are no missions, it will not be displayed
                missions.firstOrNull()?.let { firstMission ->
                    item { DailyMision(firstMission, viewModel = viewModel) }
                }

                //Contains the RefreshMissions component
                item { RefreshMissions(onRefresh = {
                    viewModel.ShuffleMissions()
                })  }
                // Mostramos el resto de misiones
                items(missions.drop(1).take(4)) { mission ->
                    CardSection(
                        mission = mission,
                        viewModel = viewModel
                    )
                }
            }
        }


    }
}


