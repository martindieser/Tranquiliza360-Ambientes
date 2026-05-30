package com.accesibilidad.accesibiliapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.accesibilidad.accesibiliapp.navigation.AppBottomBar
import com.accesibilidad.accesibiliapp.navigation.AppNavGraph
import com.accesibilidad.accesibiliapp.navigation.rememberShowBottomBar

/**
 * Root screen of the application that manages the global Scaffold and Bottom Bar.
 */
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val showBottomBar by rememberShowBottomBar(navController)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(navController)
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
