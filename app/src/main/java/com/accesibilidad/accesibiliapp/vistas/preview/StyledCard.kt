package com.accesibilidad.accesibiliapp.vistas.preview


import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@OptIn(ExperimentalMaterial3Api::class) // onClick en Card puede requerir esto dependiendo de la versión de M3
@Composable
fun StyledCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppTheme.spacing.tiny),
        colors = CardDefaults.cardColors(
            containerColor = AppTheme.colors.material.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        ),
        content = content
    )
}