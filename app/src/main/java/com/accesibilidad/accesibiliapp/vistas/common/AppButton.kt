package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class ButtonVariant {
    Primary,
    Text,
    Outlined,
    Elevated,
    FilledTonal
}

@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    content: @Composable RowScope.() -> Unit
) {
    when (variant) {
        ButtonVariant.Primary -> {
            Button(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = colors ?: ButtonDefaults.buttonColors(),
                content = content
            )
        }
        ButtonVariant.Text -> {
            TextButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = colors ?: ButtonDefaults.textButtonColors(),
                content = content
            )
        }
        ButtonVariant.Outlined -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = colors ?: ButtonDefaults.outlinedButtonColors(),
                content = content
            )
        }
        ButtonVariant.Elevated -> {
            ElevatedButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = colors ?: ButtonDefaults.elevatedButtonColors(),
                content = content
            )
        }
        ButtonVariant.FilledTonal -> {
            FilledTonalButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = colors ?: ButtonDefaults.filledTonalButtonColors(),
                content = content
            )
        }
    }
}
