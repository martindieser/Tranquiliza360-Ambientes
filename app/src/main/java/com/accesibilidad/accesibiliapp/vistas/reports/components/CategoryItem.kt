package com.accesibilidad.accesibiliapp.vistas.reports.components


import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity
import com.accesibilidad.accesibiliapp.vistas.common.AppCard
import com.accesibilidad.accesibiliapp.vistas.common.AppDropdown
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.MenuAction

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun CategoryItem(
    category: CategoryEntity,
    score: Float?,
    onClick: () -> Unit,
    onRename: (CategoryEntity) -> Unit,
    onDelete: (CategoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier,
        onClick = onClick,
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Menú de opciones
                AppDropdown(
                    actions = listOf(
                        MenuAction(
                            label = "Renombrar",
                            onClick = { onRename(category) }
                        ),
                        MenuAction(
                            label = "Eliminar",
                            onClick = { onDelete(category) },
                            isDestructive = true
                        )
                    ),
                    anchor = { onClickMenu ->
                        IconButton(onClick = onClickMenu) {
                            Icon(
                                imageVector = Icons.Filled.Folder,
                                contentDescription = "Opciones de carpeta"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.width(AppTheme.spacing.small))

                // Nombre de la categoría y puntaje
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppText(text = category.name)

                    if (score != null) {
                        AppText(text = String.format("%.2f", score))
                    }
                }
            }
        }
    )
}