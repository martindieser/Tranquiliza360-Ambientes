package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.*
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AppText(
            text = message,
            variant = TextVariant.BodyMedium,
            color = AppTheme.colors.material.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(AppTheme.spacing.xlarge)
        )
    }
}