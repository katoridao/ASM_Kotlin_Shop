package org.katoridao.asm_kot1041_ph64276.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.katoridao.asm_kot1041_ph64276.services.ViewModelApp


sealed class Screen(val route: String) {
    object Login : Screen("Login")
    object Home : Screen("Home")
    object Register : Screen("Register")
    object Detail : Screen("Detail/{productId}")
    object Settings : Screen("Settings")
    object Cart : Screen("Cart")
    object Profile : Screen("Profile")
    object ManagePro : Screen("ManagePro")
    object ManageOrders : Screen("ManageOrders")
}


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val sharedViewModel: ViewModelApp = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Home.route,
        Screen.Cart.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavItems) {
                AppBottomNavigation(
                    navController = navController,
                    onHomeReselected = { sharedViewModel.onHomeReselected() }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController, 
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(navController, sharedViewModel)
            }
            composable(Screen.Register.route) {
                RegisterScreen(navController)
            }
            composable(Screen.Home.route) {
                HomeScreen(navController, sharedViewModel)
            }
            composable(Screen.Detail.route) {
                val productId = it.arguments?.getString("productId")
                if (productId != null) {
                    DetailScreen(navController = navController, productId = productId, viewModel = sharedViewModel)
                }
            }
            composable(Screen.Settings.route) {
                SettingsScreen(navController, sharedViewModel)
            }
            composable(Screen.Cart.route) {
                CartScreen(navController, sharedViewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(navController, sharedViewModel)
            }
            composable(Screen.ManagePro.route) {
                ManageProScreen(navController)
            }
            composable(Screen.ManageOrders.route) {
                ManageOrdersScreen(navController)
            }
        }
    }
}