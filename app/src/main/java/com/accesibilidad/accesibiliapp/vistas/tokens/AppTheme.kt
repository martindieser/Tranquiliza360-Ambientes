package com.accesibilidad.accesibiliapp.vistas.tokens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

@Composable
fun AppThemeTokens(
    content: @Composable () -> Unit
) {
    val spacing = AppSpacing()
    val radius = AppRadius()
    val colors = AppColors(material = MaterialTheme.colorScheme)
    val typography = AppTypography(material = MaterialTheme.typography)

    CompositionLocalProvider(
        LocalAppSpacing provides spacing,
        LocalAppRadius provides radius,
        LocalAppColors provides colors,
        LocalAppTypography provides typography
    ) {
        content()
    }
}

object AppTheme {
    val spacing: AppSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalAppSpacing.current

    val radius: AppRadius
        @Composable
        @ReadOnlyComposable
        get() = LocalAppRadius.current

    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current
}
