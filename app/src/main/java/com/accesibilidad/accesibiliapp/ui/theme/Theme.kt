package com.accesibilidad.accesibiliapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.accesibilidad.accesibiliapp.vistas.tokens.AppThemeTokens

// Define tus colores personalizados
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF000000),         // Negro
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF5F5F5), // Gris muy claro neutro
    onPrimaryContainer = Color.Black,
    secondary = Color(0xFF666666),       // Gris medio
    onSecondary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,               // Superficie pura blanca
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF5F5F5),  // Superficie variante neutra
    onSurfaceVariant = Color.Black,
    surfaceTint = Color.White,           // Eliminar tinte rosáceo/tonal
    outline = Color(0xFFCCCCCC),         // Gris para bordes
    outlineVariant = Color(0xFFE0E0E0),  // Gris claro para divisores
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