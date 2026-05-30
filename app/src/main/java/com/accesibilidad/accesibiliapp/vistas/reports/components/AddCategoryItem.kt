package com.accesibilidad.accesibiliapp.vistas.reports.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.vistas.common.AppListItem
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun AddCategoryItem(
    onClick: () -> Unit
) {
    AppListItem(
        onClick = onClick,
        content = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppTheme.spacing.medium, horizontal = AppTheme.spacing.listSpacing),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Añadir Categoria"
                )
                Spacer(modifier = Modifier.width(AppTheme.spacing.medium))
                AppText(text = "Añadir Categoria")
            }
        }
    )
}