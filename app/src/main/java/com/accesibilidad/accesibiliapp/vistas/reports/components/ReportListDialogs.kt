package com.accesibilidad.accesibiliapp.vistas.reports.components

import androidx.compose.runtime.*
import com.accesibilidad.accesibiliapp.vistas.common.AppConfirmDialog
import com.accesibilidad.accesibiliapp.vistas.common.AppInputDialog

@Composable
internal fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    AppInputDialog(
        title = "Nombre de la categoría",
        confirmText = "Aceptar",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
internal fun RenameCategoryDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    AppInputDialog(
        title = "Nuevo nombre",
        initialValue = categoryName,
        confirmText = "Renombrar",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
internal fun DeleteCategoryDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AppConfirmDialog(
        title = "Eliminar categoría",
        message = "¿Estás seguro de eliminar $categoryName?",
        confirmText = "Eliminar",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}