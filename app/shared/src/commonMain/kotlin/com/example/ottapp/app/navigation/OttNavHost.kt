package com.example.ottapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ottapp.feature.home.HomeScreen
import com.example.ottapp.feature.splash.SplashScreen

@Composable
fun OttNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppRoute.SPLASH,
    ) {
        composable(AppRoute.SPLASH) {
            SplashScreen(
                onNavigateHome = {
                    navController.navigate(AppRoute.HOME) {
                        popUpTo(AppRoute.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(AppRoute.HOME) {
            HomeScreen()
        }
    }
}
