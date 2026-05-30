package com.accesibilidad.accesibiliapp.vistas.tokens

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

data class AppTypography(
    val material: Typography,
    // Extensiones semánticas si se requieren
    val bodyLargeBold: TextStyle = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
)

val LocalAppTypography = staticCompositionLocalOf<AppTypography> {
    error("No AppTypography provided")
}
