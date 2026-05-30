package com.accesibilidad.accesibiliapp.vistas.tokens

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class AppSpacing(
    val tiny: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val xlarge: Dp = 32.dp,
    val huge: Dp = 48.dp,
    val listSpacing: Dp = 12.dp
)

val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
