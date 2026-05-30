package com.accesibilidad.accesibiliapp.vistas.preview

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant

@Composable
internal fun ReportNameDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    // Local state for the text input
    var reportNameText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nombre del reporte") },
        text = {
            OutlinedTextField(
                value = reportNameText,
                onValueChange = { reportNameText = it },
                label = { Text("Nombre") },
                singleLine = true
            )
        },
        confirmButton = {
            AppButton(
                onClick = { onConfirm(reportNameText) },
                enabled = reportNameText.isNotBlank() // Good practice: disable if empty
            ) {
                Text("Guardar")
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