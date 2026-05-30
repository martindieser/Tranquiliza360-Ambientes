package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant

@Composable
fun AppInputDialog(
    title: String,
    initialValue: String = "",
    confirmText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { AppText(title) },
        text = {
            AppTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )
        },
        confirmButton = {
            AppButton(onClick = {
                onConfirm(text)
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