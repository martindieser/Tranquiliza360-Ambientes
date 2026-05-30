package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun AppConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            AppButton(onClick = {
                onConfirm()
                onDismiss()
            }) {
                Text(confirmText)
            }
        },
        dismissButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}