package com.example.habby_app.views.home

import androidx.compose.foundation.Image
import com.example.habby_app.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.habby_app.views.home.components.BottomNavBar
import com.example.habby_app.presentation.ViewModel.HomeViewModel
import com.example.habby_app.presentation.ViewModel.MissionViewModel.MissionViewModel
import com.example.habby_app.presentation.ViewModel.ProfileViewModel

import com.example.habby_app.views.home.components.InfoCard
import com.example.habby_app.views.home.components.ProgressBarComponent
import com.example.habby_app.views.missions.components.TopNavigationBar

/**
 * Builds the Home screen UI and binds state to the view.
 * Loads tree level, shows daily mission, renders the tree with active item, and a progress bar.
 *
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    onMissionClick: () -> Unit,
    onclickQuizzes: () -> Unit,
    onclickMissions: () -> Unit,
    onclickHome: () -> Unit,
    onclickShop: () -> Unit,
    onclickLeaderboard: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    viewModelM: MissionViewModel = hiltViewModel(),
    navergarDailyMissions: () -> Unit,
    viewmodel1: ProfileViewModel = hiltViewModel()
) {
    val treeState by viewModel.tree.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val missions by viewModelM.missions.collectAsState()

    val activeItem by viewModel.activeItem.collectAsState()

    val stats by viewmodel1.stats.collectAsState()

    // first load for tree level
    LaunchedEffect(Unit) {
        viewModel.loadTreeLevel()
    }

    // recompose on active item changes
    LaunchedEffect(activeItem) {
        // no action needed, ensures UI updates when active item changes
    }

    // scaffold with top and bottom navigation

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        topBar = { TopNavigationBar(navController = navController, stats = stats.firstOrNull()) },
        bottomBar = { BottomNavBar(
            selectedTab = "home",
            onclickQuizzes = onclickQuizzes,
            onclickMissions = onclickMissions,
            onclickHome = onclickHome,
            onclickShop = onclickShop,
            onclickLeaderboard = onclickLeaderboard
        ) }
    ) { paddingValues ->
        // main vertical content
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.fondo),
                contentDescription = "Fondo Home",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {

            item { Spacer(modifier = Modifier.height(16.dp)) }

            /**
             * This section fetches the first mission and
             * calls the InfoCard to display the received data.
             */
            missions.firstOrNull()?.let { firstMission ->
                item { InfoCard(firstMission, navergarDailyMissions) }

            }


            /**
             * This section displays the tree drawable depending on the user's level
             */
            item {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    val currentLevel = treeState.firstOrNull()?.treeLevel ?: 1
                    val treeDrawable = viewModel.getTreeDrawableForLevel(currentLevel)

                    // Box is used to stack the tree and the item
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Image helps us to better manage how to display the tree
                        Image(
                            painter = painterResource(id = treeDrawable),
                            contentDescription = "Tree Level $currentLevel",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .fillMaxHeight(0.75f),
                            alignment = Alignment.Center
                        )

                        activeItem?.let { item ->
                            if (item.itemStatus == "true") {
                                AsyncImage(
                                    model = item.itemUrl,
                                    contentDescription = "Item activo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(230.dp)
                                        .align(Alignment.TopCenter)
                                        .offset(y = -80 .dp)
                                )
                            }
                        }
                    }

                }
            }


            /**
             * This section calls the progress bar component to display
             * the current level of the user and the next level.
             */
            item {
                if(isLoading){
                    CircularProgressIndicator()
                } else {
                    val currentLevel = treeState.firstOrNull()?.treeLevel ?: 1
                    val (progress, totalForBar) = viewModel.getRelativeProgress(currentLevel)

                    ProgressBarComponent(
                        current = progress,
                        total = totalForBar,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        progressColor = Color(0xFF4CAF50),
                        backgroundColor = Color(0xFFE0E0E0),
                        textColor = Color.Black
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
        }
    }
}