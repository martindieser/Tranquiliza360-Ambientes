package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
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
    var isFocused by remember { mutableStateOf(false) }

    // Lógica automática: Si el texto tiene saltos de línea, permitimos expansión aunque singleLine sea true.
    val isMultilineContent = value.contains("\n")
    val canExpand = !singleLine || isMultilineContent

    Column(modifier = modifier.animateContentSize()) {
        // Label arriba del campo
        if (label != null) {
            AppText(
                text = label,
                variant = TextVariant.LabelLarge,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
            )
        }

        val placeholderComposable: @Composable (() -> Unit)? = placeholder?.let { { AppText(it, variant = TextVariant.BodyMedium) } }

        val fieldModifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focusState -> isFocused = focusState.isFocused }

        // Si puede expandirse y NO tiene foco, mostramos solo 1 línea (cortado).
        // Si tiene foco, mostramos todo.
        val maxLines = if (canExpand && !isFocused) 1 else Int.MAX_VALUE

        when (variant) {
            TextFieldVariant.Filled -> {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = fieldModifier,
                    placeholder = placeholderComposable,
                    isError = isError,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    singleLine = !canExpand, // Si puede expandirse, desactivamos el singleLine estricto
                    maxLines = maxLines,
                    readOnly = readOnly,
                    trailingIcon = trailingIcon,
                    colors = TextFieldDefaults.colors()
                )
            }
            TextFieldVariant.Outlined -> {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = fieldModifier,
                    placeholder = placeholderComposable,
                    isError = isError,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    singleLine = !canExpand, // Si puede expandirse, desactivamos el singleLine estricto
                    maxLines = maxLines,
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
