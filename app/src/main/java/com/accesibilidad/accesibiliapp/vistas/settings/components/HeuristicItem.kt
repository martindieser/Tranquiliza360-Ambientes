package com.accesibilidad.accesibiliapp.vistas.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.vistas.common.AppListItem
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun HeuristicItem(
    heuristic: Heuristic,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    AppListItem(onClick = onClick) {
        Row(
            modifier = Modifier.padding(horizontal = AppTheme.spacing.medium, vertical = AppTheme.spacing.small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText(
                text = heuristic.name,
                modifier = Modifier.weight(1f),
                variant = TextVariant.BodyLarge
            )

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar heurística",
                    tint = AppTheme.colors.material.error
                )
            }
        }
    }
}