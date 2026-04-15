package com.rosssh.anonymous.ui.navigation

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rosssh.anonymous.ui.screen.CallScreen
import com.rosssh.anonymous.ui.screen.HomeScreen
import com.rosssh.anonymous.ui.screen.MatchingScreen
import com.rosssh.anonymous.ui.screen.SettingsScreen
import com.rosssh.anonymous.ui.screen.SplashScreen
import com.rosssh.anonymous.ui.viewmodel.CallViewModel
import com.rosssh.anonymous.ui.viewmodel.HomeViewModel
import com.rosssh.anonymous.ui.viewmodel.SettingsViewModel
import java.net.URLDecoder
import java.net.URLEncoder

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val MATCHING = "matching/{sessionId}/{displayName}"
    const val CALL = "call/{roomName}/{token}/{livekitUrl}/{sessionId}"

    fun matching(sessionId: String, displayName: String): String {
        return "matching/$sessionId/$displayName"
    }

    fun call(roomName: String, token: String, livekitUrl: String, sessionId: String): String {
        val encodedUrl = URLEncoder.encode(livekitUrl, "UTF-8")
        val encodedToken = URLEncoder.encode(token, "UTF-8")
        return "call/$roomName/$encodedToken/$encodedUrl/$sessionId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel()
    val application = LocalContext.current.applicationContext as Application
    val settingsViewModel = remember { SettingsViewModel(application) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // Splash Screen
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable(Routes.HOME) {
            HomeScreen(
                onStartMatching = {
                    val session = homeViewModel.getSession()
                    if (session != null) {
                        navController.navigate(
                            Routes.matching(session.sessionId, session.displayName)
                        )
                    }
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
                homeViewModel = homeViewModel
            )
        }

        // Settings Screen
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settingsViewModel = settingsViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Matching Screen
        composable(
            route = Routes.MATCHING,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.StringType },
                navArgument("displayName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            val displayName = backStackEntry.arguments?.getString("displayName") ?: ""

            MatchingScreen(
                sessionId = sessionId,
                displayName = displayName,
                onMatchFound = { roomName, token, livekitUrl ->
                    navController.navigate(
                        Routes.call(roomName, token, livekitUrl, sessionId)
                    ) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        // Call Screen
        composable(
            route = Routes.CALL,
            arguments = listOf(
                navArgument("roomName") { type = NavType.StringType },
                navArgument("token") { type = NavType.StringType },
                navArgument("livekitUrl") { type = NavType.StringType },
                navArgument("sessionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val roomName = backStackEntry.arguments?.getString("roomName") ?: ""
            val token = URLDecoder.decode(
                backStackEntry.arguments?.getString("token") ?: "", "UTF-8"
            )
            val livekitUrl = URLDecoder.decode(
                backStackEntry.arguments?.getString("livekitUrl") ?: "", "UTF-8"
            )
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""

            val callViewModel = remember {
                CallViewModel(application)
            }

            CallScreen(
                roomName = roomName,
                token = token,
                livekitUrl = livekitUrl,
                sessionId = sessionId,
                callViewModel = callViewModel,
                onCallEnded = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                onNextUser = {
                    // End current call and go back to matching
                    callViewModel.endCall()
                    val displayName = homeViewModel.getSession()?.displayName ?: "User"
                    navController.navigate(
                        Routes.matching(sessionId, displayName)
                    ) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                }
            )
        }
    }
}
