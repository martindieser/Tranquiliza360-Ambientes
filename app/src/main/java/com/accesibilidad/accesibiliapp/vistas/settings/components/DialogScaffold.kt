package com.accesibilidad.accesibiliapp.vistas.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun DialogScaffold(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmButtonText: String = "Guardar",
    showCancelButton: Boolean = false,
    cancelButtonText: String = "Cancelar",
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AppTheme.radius.large),
            // Si necesitas colores específicos, agrégalos aquí, si no usa los defaults de Material3
        ) {
            Column(
                modifier = Modifier.padding(AppTheme.spacing.large)
            ) {
                // Título
                AppText(
                    text = title,
                    variant = TextVariant.HeadlineSmall
                )

                Spacer(modifier = Modifier.height(AppTheme.spacing.medium))

                // Contenido (inyectado)
                content()

                Spacer(modifier = Modifier.height(AppTheme.spacing.large))

                // Botones
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showCancelButton) {
                        AppButton(
                            variant = ButtonVariant.Text,
                            onClick = onDismiss
                        ) {
                            AppText(text = cancelButtonText)
                        }
                    }
                    AppButton(
                        variant = ButtonVariant.Text,
                        onClick = onConfirm
                    ) {
                        AppText(text = confirmButtonText)
                    }
                }
            }
        }
    }
}