package com.example.habby_app.Navigation

import android.util.Log
import com.example.habby_app.views.Intro.IntroScreen
import com.example.habby_app.views.Intro.IntroScreen2
import com.example.habby_app.views.Intro.IntroScreen3
import com.example.habby_app.views.missions.DailyMissionsScreen
import com.example.habby_app.views.store.StoreScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habby_app.Domain.QuizzDomain
import com.example.habby_app.presentation.ViewModel.AuthViewModel
import com.example.habby_app.presentation.ViewModel.QuestionViewModel
import com.example.habby_app.presentation.ViewModel.QuizzViewModel
import com.example.habby_app.views.Intro.IntroScreen
import com.example.habby_app.views.Intro.IntroScreen2
import com.example.habby_app.views.Intro.IntroScreen3
import com.example.habby_app.views.Perfil.PerfilScreen
import com.example.habby_app.views.login.LoginScreen
import com.example.habby_app.views.missions.DailyMissionsScreen

import com.example.habby_app.views.Intro.IntroScreen
import com.example.habby_app.views.Intro.IntroScreen2
import com.example.habby_app.views.Intro.IntroScreen3
import com.example.habby_app.views.Leaderboard.LeaderBoardScreen
import com.example.habby_app.views.Quizz.CompletarQuizz.CompletarQuizzScreen
import com.example.habby_app.views.Quizz.CompletarQuizz.Components.FinalScorePreview
import com.example.habby_app.views.Splash.SplashScreen
import com.example.habby_app.views.Quizz.QuizzScreen
import com.example.habby_app.views.missions.DailyMissionsScreen
import com.example.habby_app.views.sign_up.SignUpScreen
import com.example.habby_app.views.home.HomeScreen
import com.example.habby_app.views.Settings.SettingsScreen
import com.example.habby_app.views.Settings.PersonalInformationEditScreen
import com.example.habby_app.views.Settings.SecurityPrivacyScreen
import com.example.habby_app.views.store.components.StoreContent

// ----------------------
// Rutas de navegación
// ----------------------
sealed class Screen(val route: String) {

    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")

    object Intro1 : Screen("intro1")
    object Intro2 : Screen("intro2")
    object Intro3 : Screen("intro3")
    object Missions : Screen("missions")
    object RouteMission : Screen("route_mission")
    object RouteQuizzes : Screen("route_quizzes")
    object RouteHome : Screen("route_home")
    object RouteShop : Screen("route_shop")
    object RouteLeaderboard : Screen("route_leaderboard")
    object Settings : Screen("settings")
    object SettingsEditInfo : Screen("settings_edit_info")
    object SettingsSecurity : Screen("settings_security")

    object CompletarQuizz : Screen("completar_quizz/{quizId}") {
        // Función auxiliar para crear la ruta
        fun createRoute(quizId: Int) = "completar_quizz/$quizId"
    }

    object FinalScore : Screen("finalscore/{quizId}") {
        fun createRoute(quizId: Int) = "finalscore/$quizId"
    }
}
@Composable
fun habbyNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        composable(Screen.Splash.route){
            SplashScreen(navController = navController)
        }
        // -------- Intro flow --------
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.RouteHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.Signup.route) },
                onNavigateToForgotPassword = { /* Implementación futura */ }
            )
        }

        composable(Screen.Intro1.route) {
            IntroScreen(
                onStartClick = { navController.navigate(Screen.Intro2.route) }
            )
        }

        composable(Screen.Intro2.route) {
            IntroScreen2(
                onStartClick = { navController.navigate(Screen.Intro3.route) }
            )
        }

        composable(Screen.Intro3.route) {
            var loginCheckCompleted by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                authViewModel.checkLoginStatus()
                loginCheckCompleted = true
                Log.d("IntroScreen3", "Login status after check: isLoggedIn=$isLoggedIn")
            }

            IntroScreen3(
                onStartClick = {
                    Log.d("IntroScreen3", "onStartClick: isLoggedIn=$isLoggedIn, loginCheckCompleted=$loginCheckCompleted")
                    if (loginCheckCompleted) {
                        if (isLoggedIn) {
                            navController.navigate(Screen.RouteHome.route) {
                                popUpTo(Screen.Intro1.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Intro1.route) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        // -------- Signup --------
        composable(Screen.Signup.route) {
            SignUpScreen(
                onNavigateToIntro = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                }
            )
        }

        // -------- Main flow --------
        composable(Screen.Missions.route) {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                DailyMissionsScreen(
                    navController = navController,
                    onMissionClick = {
                        navController.navigate(Screen.RouteMission.route)
                    },
                    onclickQuizzes = {
                        navController.navigate(Screen.RouteQuizzes.route)
                    },
                    onclickMissions = {
                        navController.navigate(Screen.Missions.route)
                    },
                    onclickHome = {
                        navController.navigate(Screen.RouteHome.route)
                    },
                    onclickShop = {
                        navController.navigate(Screen.RouteShop.route)
                    },
                    onclickLeaderboard = {
                        navController.navigate(Screen.RouteLeaderboard.route)
                    }
                )
            }
        }

        composable(Screen.RouteMission.route) { // Profile Screen route
             /*
             *
             * This function represents the Profile Screen in the navigation graph.
             * It includes navigation callbacks for various sections of the app.
             *
             */
            PerfilScreen(
                selectedNavTab = "home", //por defecto
                onclickQuizzes = {
                    navController.navigate(Screen.RouteQuizzes.route)
                },
                onclickMissions = {
                    navController.navigate(Screen.Missions.route)
                },
                onclickHome = {
                    navController.navigate(Screen.RouteHome.route)
                },
                onclickShop = {
                    navController.navigate(Screen.RouteShop.route)
                },
                onclickLeaderboard = {
                    navController.navigate(Screen.RouteLeaderboard.route)
                },
                navController = navController
            )
        }

        composable(Screen.RouteQuizzes.route) {
            QuizzScreen(
                onMissionClick = {
                    navController.navigate(Screen.RouteMission.route)
                },
                onclickQuizzes = {
                    navController.navigate(Screen.RouteQuizzes.route)
                },
                onclickMissions = {
                    navController.navigate(Screen.Missions.route)
                },
                onclickHome = {
                    navController.navigate(Screen.RouteHome.route)
                },
                onclickShop = {
                    navController.navigate(Screen.RouteShop.route)
                },
                onclickLeaderboard = {
                    navController.navigate(Screen.RouteLeaderboard.route)
                },
                navController = navController
            )
        }

        composable(Screen.RouteHome.route) {
            HomeScreen(
                onMissionClick = {
                    navController.navigate(Screen.RouteMission.route)
                },
                onclickQuizzes = {
                    navController.navigate(Screen.RouteQuizzes.route)
                },
                onclickMissions = {
                    navController.navigate(Screen.Missions.route)
                },
                onclickHome = {
                    navController.navigate(Screen.RouteHome.route)
                },
                onclickShop = {
                    navController.navigate(Screen.RouteShop.route)
                },
                onclickLeaderboard = {
                    navController.navigate(Screen.RouteLeaderboard.route)
                },
                navController = navController,

                navergarDailyMissions ={
                    navController.navigate(Screen.Missions.route)
                }
            )
        }

        composable(Screen.RouteShop.route) {
            StoreScreen(
                navController = navController,
                onclickQuizzes = {
                    navController.navigate(Screen.RouteQuizzes.route)
                },
                onclickMissions = {
                    navController.navigate(Screen.Missions.route)
                },
                onclickHome = {
                    navController.navigate(Screen.RouteHome.route)
                },
                onclickShop = {
                    navController.navigate(Screen.RouteShop.route)
                },
                onclickLeaderboard = {
                    navController.navigate(Screen.RouteLeaderboard.route)
                }
            )
        }


        composable(Screen.RouteLeaderboard.route){
            LeaderBoardScreen (
                navController = navController,
                onclickQuizzes = {
                    navController.navigate(Screen.RouteQuizzes.route)
                },
                onclickMissions = {
                    navController.navigate(Screen.Missions.route)
                },
                onclickHome = {
                    navController.navigate(Screen.RouteHome.route)
                },
                onclickShop = {
                    navController.navigate(Screen.RouteShop.route)
                },
                onclickLeaderboard = {
                    navController.navigate(Screen.RouteLeaderboard.route)
                }
            )
        }


        // settingsScreen
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.SettingsEditInfo.route) {
            PersonalInformationEditScreen(navController = navController)
        }

        composable(Screen.SettingsSecurity.route) {
            SecurityPrivacyScreen(navController = navController)
        }

        composable(
            route = Screen.CompletarQuizz.route,
            arguments = listOf(
                navArgument("quizId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getInt("quizId") ?: -1
            val viewModel: QuestionViewModel = hiltViewModel()

            LaunchedEffect(quizId) {
                if (quizId != -1) {
                    viewModel.loadQuestions(quizId)
                }
            }

            CompletarQuizzScreen(
                navController = navController,
                viewModel = viewModel,
                quizId = quizId,
            )
        }

        composable(
            route = Screen.FinalScore.route,
            arguments = listOf(
                navArgument("quizId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getInt("quizId") ?: -1

            // Obtener el BackStackEntry anterior (debería ser CompletarQuizz)
            val previousEntry = remember(navController.currentBackStackEntry) {
                navController.previousBackStackEntry
            }

            // Usar el ViewModel de la pantalla anterior
            val viewModel: QuestionViewModel = if (previousEntry != null) {
                hiltViewModel(viewModelStoreOwner = previousEntry)
            } else {
                hiltViewModel()
            }

            val qviewModel: QuizzViewModel = hiltViewModel()

            FinalScorePreview(
                navController = navController,
                viewModel = viewModel,
                quizId = quizId,
                qviewModel = qviewModel
            )
        }



    }


}


@Composable
fun MissionsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Missions Screen")
    }
}





@Composable
fun ShopScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Shop Screen")
    }
}

@Composable
fun DeletedRoute1Screen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Deleted Route 1 Screen")
    }
}

@Composable
fun DeletedRoute2Screen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Deleted Route 2 Screen")
    }
}

@Composable
fun DeletedRoute3Screen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "Deleted Route 3 Screen")
    }
}
