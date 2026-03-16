package org.katoridao.asm_kot1041_ph64276.screens

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import org.katoridao.asm_kot1041_ph64276.R

@Composable
fun AppBottomNavigation(navController: NavController, onHomeReselected: () -> Unit) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Cart,
        BottomNavItem.Settings
    )
    NavigationBar(containerColor = AntiqueWhite) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        items.forEach { item ->
            val isSelected = currentRoute == item.screen_route
            NavigationBarItem(
                icon = {
                    if (item.icon != null) {
                        Icon(
                            painterResource(id = item.icon),
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (item.imageVector != null) {
                        Icon(
                            item.imageVector,
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = { Text(text = item.title) },
                alwaysShowLabel = true,
                selected = isSelected,
                onClick = {
                    if (item.screen_route == Screen.Home.route && isSelected) {
                        onHomeReselected()
                    } else {
                        navController.navigate(item.screen_route) {
                            navController.graph.startDestinationRoute?.let { route ->
                                popUpTo(route) {
                                    saveState = true
                                }
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SaddleBrown,
                    selectedTextColor = SaddleBrown,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = AntiqueWhite
                )
            )
        }
    }
}

sealed class BottomNavItem(
    val title: String,
    val icon: Int?,
    val imageVector: ImageVector?,
    val screen_route: String
) {
    object Home : BottomNavItem("Home", null, Icons.Default.Home, Screen.Home.route)
    object Cart : BottomNavItem("Cart", R.drawable.cart, null, Screen.Cart.route)
    object Settings : BottomNavItem("Settings", null, Icons.Default.Settings, Screen.Settings.route)
}