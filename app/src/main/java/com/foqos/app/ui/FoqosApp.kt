package com.foqos.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.foqos.app.ui.screens.HomeScreen
import com.foqos.app.ui.screens.ProfileDetailScreen
import com.foqos.app.ui.screens.ProfileListScreen
import com.foqos.app.util.NFCScanner
import com.foqos.app.util.StrategyManager

/**
 * Main app composable with navigation
 * Equivalent to iOS's NavigationStack in HomeView
 */
@Composable
fun FoqosApp(
    strategyManager: StrategyManager,
    nfcScanner: NFCScanner
) {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                strategyManager = strategyManager,
                nfcScanner = nfcScanner,
                onNavigateToProfiles = { navController.navigate("profiles") },
                onNavigateToProfile = { profileId ->
                    navController.navigate("profile/$profileId")
                }
            )
        }
        
        composable("profiles") {
            ProfileListScreen(
                onNavigateBack = { navController.popBackStack() },
                onEditProfile = { profileId ->
                    navController.navigate("profile/$profileId")
                }
            )
        }
        
        composable("profile/{profileId}") { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId")
            ProfileDetailScreen(
                profileId = profileId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
