package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun LoadingScreen(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.material.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                color = AppTheme.colors.material.primary
            )
            Spacer(modifier = Modifier.height(AppTheme.spacing.medium))
            AppText(
                text = text,
                variant = TextVariant.BodyLarge
            )
        }
    }
}