package com.accesibilidad.accesibiliapp.vistas.settings.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.data.repository.json
import com.accesibilidad.accesibiliapp.vistas.common.AppButton
import com.accesibilidad.accesibiliapp.vistas.common.AppDialogScaffold
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.AppTextField
import com.accesibilidad.accesibiliapp.vistas.common.ButtonVariant
import com.accesibilidad.accesibiliapp.vistas.common.TextFieldVariant
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import com.accesibilidad.accesibiliapp.vistas.settings.factory.HeuristicFactory
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditHeuristicDialog(
    heuristicToEdit: Heuristic?,
    labels: List<String>,
    labelToIdMap: Map<String, String>,
    onDismiss: () -> Unit,
    onSave: (Heuristic) -> Unit
) {
    // Instanciamos la fábrica con los nombres mostrados (labels)
    val factory = remember(labels) { HeuristicFactory(labels) }
    val idToLabelMap = remember(labelToIdMap) { labelToIdMap.entries.associate { it.value to it.key } }
    val isEditing = heuristicToEdit != null

    // Estado del Tipo de Heurística
    var selectedType by remember {
        mutableStateOf(
            if (isEditing && heuristicToEdit != null) heuristicToEdit::class.simpleName!!
            else factory.getHeuristicTypes().firstOrNull() ?: ""
        )
    }

    // Estado de los Valores del Formulario
    var inputValues by remember { mutableStateOf(mapOf<String, String>()) }

    // Efecto para cargar datos iniciales (Crear vs Editar)
    LaunchedEffect(heuristicToEdit, selectedType) {
        inputValues = if (isEditing && heuristicToEdit != null && heuristicToEdit::class.simpleName == selectedType) {
            // Pasamos idToLabelMap para que convierta IDs técnicos en nombres para la UI
            heuristicToMap(heuristicToEdit, idToLabelMap) 
        } else {
            factory.getDefaultsFor(selectedType)
        }
    }

    AppDialogScaffold(
        title = if (isEditing) "Editar Heurística" else "Agregar Heurística",
        onDismiss = onDismiss,
        confirmButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = {
                    try {
                        val valuesWithIds = inputValues.toMutableMap().apply {
                            this["targets"]?.let { targetsStr ->
                                val ids = targetsStr.split(",")
                                    .map { it.trim() }
                                    .map { labelToIdMap[it] ?: it }
                                    .joinToString(",")
                                put("targets", ids)
                            }
                        }
                        val newHeuristic = factory.create(selectedType, valuesWithIds)
                        onSave(newHeuristic)
                        onDismiss()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            ) {
                AppText(if (isEditing) "Guardar" else "Agregar")
            }
        },
        dismissButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = onDismiss
            ) {
                AppText("Cancelar")
            }
        },
        content = {
            // Selector de Tipo
            if (!isEditing) {
                HeuristicTypeSelector(
                    types = factory.getHeuristicTypes(),
                    selectedType = selectedType,
                    onTypeSelected = { newType ->
                        selectedType = newType
                        inputValues = factory.getDefaultsFor(newType)
                    }
                )
                Spacer(modifier = Modifier.height(AppTheme.spacing.medium))
            }

            // Renderizado del Formulario Dinámico
            factory.HeuristicFormBody(
                type = selectedType,
                inputValues = inputValues,
                onValueChange = { key, value ->
                    inputValues = inputValues.toMutableMap().apply { put(key, value) }
                }
            )
        }
    )
}

@Composable
fun DeleteHeuristicDialog(
    heuristicName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AppDialogScaffold(
        onDismiss = onDismiss,
        title = "Eliminar Heurística",
        content = {
            AppText(text = "¿Estás seguro de que deseas eliminar \"$heuristicName\"?")
        },
        confirmButton = {
            AppButton(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppTheme.colors.material.error)
            ) { AppText(text = "Eliminar") }
        },
        dismissButton = {
            AppButton(
                variant = ButtonVariant.Text,
                onClick = onDismiss
            ) { AppText(text = "Cancelar") }
        }
    )
}

// --- Componentes Privados Auxiliares ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeuristicTypeSelector(
    types: List<String>,
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        AppTextField(
            value = selectedType,
            onValueChange = {},
            readOnly = true,
            label = "Tipo de heurística",
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            variant = TextFieldVariant.Filled,
            modifier = Modifier.menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            types.forEach { type ->
                DropdownMenuItem(
                    text = { AppText(text = type) },
                    onClick = {
                        onTypeSelected(type)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Lógica pura: Convierte el objeto Heuristic a Map<String, String> para la UI
private fun heuristicToMap(heuristic: Heuristic, idToLabelMap: Map<String, String>): Map<String, String> {
    return try {
        val jsonString = json.encodeToString(PolymorphicSerializer(Heuristic::class), heuristic)
        val jsonElement = json.parseToJsonElement(jsonString).jsonObject

        jsonElement.mapValues { entry ->
            val value = entry.value
            when {
                entry.key == "targets" && value is JsonArray -> {
                    // Convertimos IDs técnicos de vuelta a nombres legibles para el formulario
                    value.joinToString(",") { 
                        val id = it.jsonPrimitive.content
                        idToLabelMap[id] ?: id
                    }
                }
                value is JsonPrimitive -> value.content
                value is JsonArray -> value.joinToString(",") { it.jsonPrimitive.content }
                else -> value.toString()
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        emptyMap()
    }
}