package com.accesibilidad.accesibiliapp.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import androidx.compose.runtime.*
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

/**
 * State helper to determine if the bottom bar should be visible based on the current route.
 */
@Composable
fun rememberShowBottomBar(navController: NavController): State<Boolean> {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    return remember(currentRoute) {
        mutableStateOf(
            currentRoute == AppRoute.ProjectList.route || 
            currentRoute == AppRoute.HeuristicMenu.route
        )
    }
}

/**
 * Global Bottom Navigation Bar component.
 */
@Composable
fun AppBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Folder, contentDescription = "Proyectos") },
            label = { AppText(text = "Proyectos") },
            selected = currentDestination?.hierarchy?.any { it.route == AppRoute.ProjectList.route } == true,
            onClick = {
                navController.navigate(AppRoute.ProjectList.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "Heurísticas") },
            label = { AppText(text = "Heurísticas") },
            selected = currentDestination?.hierarchy?.any { it.route == AppRoute.HeuristicMenu.route } == true,
            onClick = {
                navController.navigate(AppRoute.HeuristicMenu.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        )
    }
}
