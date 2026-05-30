package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

enum class CardVariant {
    Default,
    Elevated,
    Outlined
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    variant: CardVariant = CardVariant.Default,
    containerColor: Color = AppTheme.colors.material.surface,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .padding(horizontal = AppTheme.spacing.medium, vertical = AppTheme.spacing.tiny)

    when (variant) {
        CardVariant.Default -> {
            Card(
                onClick = onClick ?: {},
                enabled = onClick != null,
                modifier = cardModifier,
                shape = shape,
                colors = CardDefaults.cardColors(containerColor = containerColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                content = content
            )
        }
        CardVariant.Elevated -> {
            ElevatedCard(
                onClick = onClick ?: {},
                enabled = onClick != null,
                modifier = cardModifier,
                shape = shape,
                colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                content = content
            )
        }
        CardVariant.Outlined -> {
            OutlinedCard(
                onClick = onClick ?: {},
                enabled = onClick != null,
                modifier = cardModifier,
                shape = shape,
                colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                border = BorderStroke(1.dp, AppTheme.colors.material.outlineVariant),
                content = content
            )
        }
    }
}
