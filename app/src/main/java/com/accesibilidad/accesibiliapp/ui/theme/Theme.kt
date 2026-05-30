package com.accesibilidad.accesibiliapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.accesibilidad.accesibiliapp.vistas.tokens.AppThemeTokens

// Define tus colores personalizados
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF000000),         // ← Negro para elementos primarios
    onPrimary = Color.White,
    primaryContainer = Color(0xFF333333), // ← Gris oscuro
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF666666),       // ← Gris medio
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    error = Color(0xFFB00020),
    onError = Color.White
)

// Opcional: tema oscuro
private val DarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF121212),
    onSurface = Color.White
)

@Composable
fun AccesibiliAppTheme(
    darkTheme: Boolean = false, // Puedes forzar siempre claro con false
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Define tu tipografía si la tienes
    ) {
        AppThemeTokens {
            content()
        }
    }
}