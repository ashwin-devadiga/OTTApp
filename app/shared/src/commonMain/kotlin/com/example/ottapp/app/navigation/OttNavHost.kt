package com.example.ottapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.example.ottapp.core.domain.model.MediaType
import com.example.ottapp.feature.detail.DetailScreen
import com.example.ottapp.feature.home.HomeScreen
import com.example.ottapp.feature.login.LoginScreen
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
                onNavigateLogin = {
                    navController.navigate(AppRoute.LOGIN) {
                        popUpTo(AppRoute.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(AppRoute.LOGIN) {
            LoginScreen(
                onNavigateHome = {
                    navController.navigate(AppRoute.HOME) {
                        popUpTo(AppRoute.LOGIN) { inclusive = true }
                    }
                },
            )
        }
        composable(AppRoute.HOME) {
            HomeScreen(
                onOpenTitle = { id, mediaType ->
                    navController.navigate(
                        AppRoute.detail(mediaType.name, id),
                    )
                },
            )
        }
        composable(
            route = AppRoute.DETAIL,
            arguments = listOf(
                navArgument("mediaType") { type = NavType.StringType },
                navArgument("id") { type = NavType.IntType },
            ),
        ) { entry ->
            val args = entry.arguments
            val mediaTypeName = args?.read { getStringOrNull("mediaType") }.orEmpty()
            val titleId = args?.read { getIntOrNull("id") } ?: 0
            val mediaType = runCatching { MediaType.valueOf(mediaTypeName) }.getOrNull()
                ?: MediaType.MOVIE
            DetailScreen(
                mediaType = mediaType,
                titleId = titleId,
                onBack = { navController.popBackStack() },
                onOpenTitle = { id, type ->
                    navController.navigate(AppRoute.detail(type.name, id))
                },
            )
        }
    }
}
