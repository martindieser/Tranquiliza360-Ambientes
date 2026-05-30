package com.accesibilidad.accesibiliapp.vistas.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val material: ColorScheme,
    // Podríamos añadir colores semánticos puros aquí si fuera necesario
    val success: Color = Color(0xFF4CAF50),
    val warning: Color = Color(0xFFFFC107)
)

val LocalAppColors = staticCompositionLocalOf<AppColors> {
    error("No AppColors provided")
}
