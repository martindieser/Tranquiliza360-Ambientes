package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun AppListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {

    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier
            .padding(horizontal = AppTheme.spacing.medium, vertical = AppTheme.spacing.tiny)
            .fillMaxWidth()
            .defaultMinSize(minHeight = AppTheme.spacing.huge),
        shape = MaterialTheme.shapes.medium,
        color = AppTheme.colors.material.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppTheme.spacing.medium, vertical = AppTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}