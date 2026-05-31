package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

// --- Estructuras para Menús de Acción ---

data class MenuAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val isDestructive: Boolean = false
)

// --- AppDropdown (Para Acciones/Contextual) ---

@Composable
fun AppDropdown(
    actions: List<MenuAction>,
    anchor: @Composable (onClick: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        anchor { expanded = true }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            actions.forEach { action ->
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (action.icon != null) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (action.isDestructive) MaterialTheme.colorScheme.error else LocalContentColor.current
                                )
                                Spacer(Modifier.width(12.dp))
                            }
                            AppText(
                                text = action.label,
                                color = if (action.isDestructive) MaterialTheme.colorScheme.error else Color.Unspecified
                            )
                        }
                    },
                    onClick = {
                        action.onClick()
                        expanded = false
                    }
                )
            }
        }
    }
}
