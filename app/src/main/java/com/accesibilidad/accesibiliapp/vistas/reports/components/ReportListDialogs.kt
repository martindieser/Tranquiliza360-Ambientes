package com.accesibilidad.accesibiliapp.vistas.reports.components

import androidx.compose.runtime.*
import com.accesibilidad.accesibiliapp.vistas.common.*

@Composable
internal fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    AppDialogScaffold(
        title = "Nombre de la categoría",
        onDismiss = onDismiss,
        content = {
            AppTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = "Categoría..."
            )
        },
        confirmButton = {
            AppButton(onClick = {
                onConfirm(text)
                onDismiss()
            }) {
                AppText("Aceptar")
            }
        },
        dismissButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = onDismiss
            ) {
                AppText("Cancelar")
            }
        }
    )
}

@Composable
internal fun RenameCategoryDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(categoryName) }

    AppDialogScaffold(
        title = "Nuevo nombre",
        onDismiss = onDismiss,
        content = {
            AppTextField(
                value = text,
                onValueChange = { text = it }
            )
        },
        confirmButton = {
            AppButton(onClick = {
                onConfirm(text)
                onDismiss()
            }) {
                AppText("Renombrar")
            }
        },
        dismissButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = onDismiss
            ) {
                AppText("Cancelar")
            }
        }
    )
}

@Composable
internal fun DeleteCategoryDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AppDialogScaffold(
        title = "Eliminar categoría",
        onDismiss = onDismiss,
        content = {
            AppText("¿Estás seguro de eliminar $categoryName?")
        },
        confirmButton = {
            AppButton(onClick = {
                onConfirm()
                onDismiss()
            }) {
                AppText("Eliminar")
            }
        },
        dismissButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = onDismiss
            ) {
                AppText("Cancelar")
            }
        }
    )
}