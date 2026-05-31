package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun AppDialogScaffold(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        AppCard(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AppTheme.radius.medium), // Minimalist: avoid overly rounded corners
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

                if (confirmButton != null || dismissButton != null) {
                    Spacer(modifier = Modifier.height(AppTheme.spacing.large))

                    // Botones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissButton != null) {
                            dismissButton()
                        }
                        if (confirmButton != null) {
                            confirmButton()
                        }
                    }
                }
            }
        }
    }
}
