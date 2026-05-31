package com.accesibilidad.accesibiliapp.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.accesibilidad.accesibiliapp.vistas.common.AppText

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

    Column {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                icon = { Icon(Icons.Outlined.Folder, contentDescription = "Proyectos") },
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
                icon = { Icon(Icons.Outlined.Settings, contentDescription = "Heurísticas") },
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
}
