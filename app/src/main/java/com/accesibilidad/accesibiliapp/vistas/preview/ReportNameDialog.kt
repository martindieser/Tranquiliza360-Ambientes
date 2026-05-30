package com.accesibilidad.accesibiliapp.vistas.preview

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.common.AppDialogScaffold
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.AppTextField
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant

@Composable
internal fun ReportNameDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    // Local state for the text input
    var reportNameText by remember { mutableStateOf("") }

    AppDialogScaffold(
        onDismiss = onDismiss,
        title = "Nombre del reporte",
        content = {
            AppTextField(
                value = reportNameText,
                onValueChange = { reportNameText = it },
                label = "Nombre"
            )
        },
        confirmButton = {
            AppButton(
                onClick = { onConfirm(reportNameText) },
                enabled = reportNameText.isNotBlank() // Good practice: disable if empty
            ) {
                AppText("Guardar")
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