package com.volco.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.volco.app.presentation.screen.home.HomeScreen
import com.volco.app.presentation.screen.settings.SettingsScreen
import com.volco.app.presentation.screen.volume.VolumeControlScreen

object Destinations {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val VOLUME_CONTROL = "volume_control/{streamType}"
    
    fun createVolumeControlRoute(streamTypeInt: Int) = "volume_control/$streamTypeInt"
}

@Composable
fun VolCoNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Destinations.HOME
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Destinations.HOME) {
            HomeScreen(
                onNavigateToVolumeControl = { streamTypeInt ->
                    navController.navigate(Destinations.createVolumeControlRoute(streamTypeInt))
                },
                onNavigateToSettings = {
                    navController.navigate(Destinations.SETTINGS)
                }
            )
        }
        
        composable(
            route = Destinations.VOLUME_CONTROL,
            arguments = listOf(navArgument("streamType") { type = NavType.IntType })
        ) {
            VolumeControlScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(Destinations.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
