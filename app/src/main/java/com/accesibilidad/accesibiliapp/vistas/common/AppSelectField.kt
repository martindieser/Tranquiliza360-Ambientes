package com.accesibilidad.accesibiliapp.vistas.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectField(
    label: String,
    modifier: Modifier = Modifier,
    // Selección Simple
    options: List<String>,
    selectedOption: String? = null,
    onOptionSelected: ((String) -> Unit)? = null,
    // Selección Múltiple
    selectedOptions: Set<String>? = null,
    onSelectionChange: ((Set<String>) -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val isMultiSelect = selectedOptions != null

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        val displayText = selectedOptions?.joinToString(", ") ?: selectedOption ?: ""

        AppTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = label,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            variant = TextFieldVariant.Filled,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                val isSelected = selectedOptions?.contains(option) == true
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isMultiSelect) {
                                Checkbox(checked = isSelected, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                            }
                            AppText(text = option)
                        }
                    },
                    onClick = {
                        if (isMultiSelect) {
                            val newSet = if (isSelected) selectedOptions!! - option else selectedOptions!! + option
                            onSelectionChange?.invoke(newSet)
                        } else {
                            onOptionSelected?.invoke(option)
                            expanded = false
                        }
                    }
                )
            }
        }
    }
}
