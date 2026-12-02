package com.ts.touchdownstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
            TouchdownStudyTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
                            TimerScreen(
                                onLeaderboardClick = { navController.navigate("leaderboard") },
                                onYouClick = { navController.navigate("you") }
                            )
                        }
                        composable("leaderboard") {
                            LeaderboardScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                        composable("you") {
                            YouScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
