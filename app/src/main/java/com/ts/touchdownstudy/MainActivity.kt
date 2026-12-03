package com.ts.touchdownstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ts.touchdownstudy.data.repository.StudyRepository
import com.ts.touchdownstudy.ui.screens.LeaderboardScreen
import com.ts.touchdownstudy.ui.screens.SignUpScreen
import com.ts.touchdownstudy.ui.screens.TimerScreen
import com.ts.touchdownstudy.ui.screens.YouScreen
import com.ts.touchdownstudy.ui.theme.TouchdownStudyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var repository: StudyRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val isSignedUp = repository.currentUserId != -1
        val startDest = if (isSignedUp) "timerscreen" else "signup"

        setContent {
            val themeIndex by repository.themeIndexState.collectAsStateWithLifecycle(initialValue = repository.selectedThemeIndex)
            TouchdownStudyTheme(themeIndex = themeIndex) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute != "signup") {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Table") },
                                    label = { Text("Table") },
                                    selected = currentRoute == "timerscreen",
                                    onClick = {
                                        if (currentRoute != "timerscreen") {
                                            navController.navigate("timerscreen") {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Leaderboard, contentDescription = "Leaderboard") },
                                    label = { Text("Leaderboard") },
                                    selected = currentRoute == "leaderboard",
                                    onClick = {
                                        if (currentRoute != "leaderboard") {
                                            navController.navigate("leaderboard") {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Person, contentDescription = "You") },
                                    label = { Text("You") },
                                    selected = currentRoute == "you",
                                    onClick = {
                                        if (currentRoute != "you") {
                                            navController.navigate("you") {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDest,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("signup") {
                            SignUpScreen(
                                onSignedUp = {
                                    navController.navigate("timerscreen") {
                                        popUpTo("signup") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("timerscreen") {
                            TimerScreen()
                        }
                        composable("leaderboard") {
                            LeaderboardScreen()
                        }
                        composable("you") {
                            YouScreen()
                        }
                    }
                }
            }
        }
    }
}
