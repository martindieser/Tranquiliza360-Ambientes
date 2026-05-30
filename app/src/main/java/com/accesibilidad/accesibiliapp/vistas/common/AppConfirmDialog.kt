package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant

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
        title = { AppText(title) },
        text = { AppText(message) },
        confirmButton = {
            AppButton(onClick = {
                onConfirm()
                onDismiss()
            }) {
                AppText(confirmText)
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