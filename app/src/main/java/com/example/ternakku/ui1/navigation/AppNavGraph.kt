package com.example.ternakku.ui1.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui1.screens.HewanDetailScreen
import com.example.ternakku.ui1.screens.HewanFormScreen
import com.example.ternakku.ui1.screens.HewanListScreen
import com.example.ternakku.ui1.screens.LoginScreen
import com.example.ternakku.ui1.screens.RegisterScreen
import com.example.ternakku.ui1.viewmodel.AuthViewModel
import com.example.ternakku.ui1.viewmodel.HewanViewModel

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    startDestination: String
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppRoute.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoute.HewanList.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoute.Register.route)
                }
            )
        }

        composable(AppRoute.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoute.HewanList.route) {
            HewanListScreen(
                hewanViewModel = hewanViewModel,
                onAddClick = { navController.navigate(AppRoute.HewanCreate.route) },
                onEditClick = { id -> navController.navigate(AppRoute.HewanEdit.createRoute(id)) },
                onDetailClick = { id -> navController.navigate(AppRoute.HewanDetail.createRoute(id)) },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.HewanCreate.route) {
            HewanFormScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoute.HewanEdit.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            HewanFormScreen(
                hewanId = id,
                hewanViewModel = hewanViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoute.HewanDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id").orEmpty()
            HewanDetailScreen(
                hewanId = id,
                hewanViewModel = hewanViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}