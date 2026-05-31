package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

enum class TextFieldVariant {
    Filled,
    Outlined
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null,
    variant: TextFieldVariant = TextFieldVariant.Outlined
) {
    Column(modifier = modifier) {
        val labelComposable: @Composable (() -> Unit)? = label?.let { { AppText(it) } }
        val placeholderComposable: @Composable (() -> Unit)? = placeholder?.let { { AppText(it) } }

        when (variant) {
            TextFieldVariant.Filled -> {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = labelComposable,
                    placeholder = placeholderComposable,
                    isError = isError,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    singleLine = singleLine,
                    readOnly = readOnly,
                    trailingIcon = trailingIcon,
                    colors = TextFieldDefaults.colors()
                )
            }
            TextFieldVariant.Outlined -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = labelComposable,
                    placeholder = placeholderComposable,
                    isError = isError,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    singleLine = singleLine,
                    readOnly = readOnly,
                    trailingIcon = trailingIcon,
                    colors = OutlinedTextFieldDefaults.colors()
                )
            }
        }

        if (isError && errorText != null) {
            AppText(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                variant = TextVariant.BodySmall,
                modifier = Modifier.padding(start = AppTheme.spacing.medium, top = AppTheme.spacing.tiny)
            )
        } else if (helperText != null) {
            AppText(
                text = helperText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                variant = TextVariant.BodySmall,
                modifier = Modifier.padding(start = AppTheme.spacing.medium, top = AppTheme.spacing.tiny)
            )
        }
    }
}
