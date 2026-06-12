package com.accesibilidad.accesibiliapp.vistas.settings.factory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.heuristicas.ExistenceHeuristic
import com.accesibilidad.accesibiliapp.data.heuristicas.ExistenceRule
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.vistas.common.*
import com.accesibilidad.accesibiliapp.vistas.settings.components.DeleteHeuristicDialog
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class ExistenceHeuristicFactory(private val labelToIdMap: Map<String, String>) : IHeuristicFactory {

    private val json = Json { ignoreUnknownKeys = true }

    // Función auxiliar para obtener el Nombre Bonito desde el ID técnico
    private fun getLabelForId(id: String): String {
        return labelToIdMap.entries.find { it.value == id }?.key ?: id
    }

    override fun getDefaults(): Map<String, String> = mapOf(
        "id" to "",
        "name" to "",
        "rules" to "[]"
    )

    @Composable
    override fun FormBody(
        inputValues: Map<String, String>,
        onValueChange: (String, String) -> Unit
    ) {
        val rulesJson = inputValues["rules"] ?: "[]"
        val rules = remember(rulesJson) {
            try {
                json.decodeFromString<List<ExistenceRule>>(rulesJson)
            } catch (e: Exception) {
                emptyList()
            }
        }

        var editingRuleIndex by remember { mutableStateOf<Int?>(null) }
        var deletingRuleIndex by remember { mutableStateOf<Int?>(null) }
        var showAddDialog by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 450.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AppTextField(
                value = inputValues["name"] ?: "",
                onValueChange = { onValueChange("name", it) },
                label = "Nombre de la heurística",
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppText("Rúbricas incluidas:", variant = TextVariant.TitleSmall)
                AppButton(
                    onClick = { showAddDialog = true },
                    variant = ButtonVariant.Text,
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    AppText("Agregar", variant = TextVariant.LabelLarge)
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            rules.forEachIndexed { index, rule ->
                RuleItemRow(
                    rule = rule, 
                    onClick = { editingRuleIndex = index },
                    onDelete = { deletingRuleIndex = index }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)
            }
            
            if (rules.isEmpty()) {
                AppText(
                    text = "No hay rúbricas cargadas. Presiona 'Agregar' para añadir una.",
                    variant = TextVariant.BodySmall,
                    color = AppTheme.colors.material.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            }

            // Diálogo de edición
            editingRuleIndex?.let { index ->
                EditRuleDialog(
                    rule = rules[index],
                    isNew = false,
                    targetOptions = emptyList(),
                    onDismiss = { editingRuleIndex = null },
                    onSave = { updatedRule ->
                        val newRules = rules.toMutableList().apply { this[index] = updatedRule }
                        onValueChange("rules", json.encodeToString(newRules))
                        editingRuleIndex = null
                    }
                )
            }

            // Diálogo de borrado (Reutilizando componente)
            deletingRuleIndex?.let { index ->
                val uiName = getLabelForId(rules[index].targetId)
                DeleteHeuristicDialog(
                    heuristicName = uiName,
                    onDismiss = { deletingRuleIndex = null },
                    onConfirm = {
                        val newRules = rules.toMutableList().apply { removeAt(index) }
                        onValueChange("rules", json.encodeToString(newRules))
                        deletingRuleIndex = null
                    }
                )
            }

            // Diálogo de creación
            if (showAddDialog) {
                // Permitimos múltiples reglas para el mismo objeto
                val availableOptions = labelToIdMap.keys.toList()

                EditRuleDialog(
                    rule = ExistenceRule("", true, 5.0f, "Item detected", emptyList(), ""),
                    isNew = true,
                    targetOptions = availableOptions,
                    onDismiss = { showAddDialog = false },
                    onSave = { newRule ->
                        val newRules = rules + newRule
                        onValueChange("rules", json.encodeToString(newRules))
                        showAddDialog = false
                    }
                )
            }
        }
    }

    @Composable
    private fun RuleItemRow(
        rule: ExistenceRule, 
        onClick: () -> Unit,
        onDelete: () -> Unit
    ) {
        val uiName = getLabelForId(rule.targetId)
        val dependenciesStr = rule.dependentOnIds.joinToString(", ") { getLabelForId(it) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = AppTheme.colors.material.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                AppText(text = uiName, variant = TextVariant.TitleMedium)
                AppText(
                    text = if (rule.mustExist) "Requerido: PRESENTE" else "Requerido: AUSENTE",
                    variant = TextVariant.LabelSmall,
                    color = if (rule.mustExist) AppTheme.colors.material.primary else AppTheme.colors.material.error
                )
                if (dependenciesStr.isNotEmpty()) {
                    AppText(
                        text = "Cerca de: $dependenciesStr (${rule.maxDistanceCm}cm)",
                        variant = TextVariant.BodySmall,
                        color = AppTheme.colors.material.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Borrar regla",
                    tint = AppTheme.colors.material.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    @Composable
    private fun EditRuleDialog(
        rule: ExistenceRule,
        isNew: Boolean,
        targetOptions: List<String>,
        onDismiss: () -> Unit,
        onSave: (ExistenceRule) -> Unit
    ) {
        // Obtenemos el nombre actual para el estado interno
        val initialName = if (isNew) "" else getLabelForId(rule.targetId)
        
        var selectedItem by remember { mutableStateOf(initialName) }
        var mustExist by remember { mutableStateOf(rule.mustExist) }
        var message by remember { mutableStateOf(rule.messageTemplate) }
        var description by remember { mutableStateOf(rule.description) }
        var suggestionsStr by remember { mutableStateOf(rule.fixSuggestions.joinToString(", ")) }
        var score by remember { mutableStateOf(rule.score.toString()) }

        // Nuevos estados para dependencias
        var hasDependencies by remember { mutableStateOf(rule.dependentOnIds.isNotEmpty()) }
        var selectedDeps by remember { 
            mutableStateOf(rule.dependentOnIds.map { getLabelForId(it) }.toSet()) 
        }
        var distance by remember { mutableStateOf(rule.maxDistanceCm?.toString() ?: "100.0") }

        AppDialogScaffold(
            title = if (isNew) "Nueva Rúbrica" else "Editar Rúbrica: $initialName",
            onDismiss = onDismiss,
            confirmButton = {
                AppButton(variant = ButtonVariant.Text, onClick = {
                    if (!isNew || selectedItem.isNotEmpty()) {
                        val realId = labelToIdMap[selectedItem] ?: rule.targetId
                        val depIds = if (hasDependencies) selectedDeps.mapNotNull { labelToIdMap[it] } else emptyList()
                        
                        val updatedRule = rule.copy(
                            targetId = realId,
                            mustExist = mustExist,
                            messageTemplate = message,
                            description = description,
                            fixSuggestions = suggestionsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            score = score.toFloatOrNull() ?: rule.score,
                            dependentOnIds = depIds,
                            maxDistanceCm = if (hasDependencies) distance.toFloatOrNull() ?: 100.0f else null
                        )
                        onSave(updatedRule)
                    }
                }) {
                    AppText("Guardar")
                }
            },
            dismissButton = {
                AppButton(variant = ButtonVariant.Text, onClick = onDismiss) {
                    AppText("Cancelar")
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp)
            ) {
                AppText(
                    text = "Define el comportamiento esperado para este objeto.",
                    variant = TextVariant.BodySmall,
                    color = AppTheme.colors.material.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                if (isNew) {
                    if (targetOptions.isEmpty()) {
                        AppText(
                            text = "Ya has añadido todos los objetos del catálogo.",
                            variant = TextVariant.BodySmall,
                            color = AppTheme.colors.material.error,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        AppSelectField(
                            options = targetOptions,
                            selectedOption = selectedItem,
                            onOptionSelected = { selectedItem = it },
                            label = "Seleccionar Objeto del Catálogo",
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (!isNew || targetOptions.isNotEmpty()) {
                    AppSelectField(
                        options = listOf("PRESENTE", "AUSENTE"),
                        selectedOption = if (mustExist) "PRESENTE" else "AUSENTE",
                        onOptionSelected = { mustExist = (it == "PRESENTE") },
                        label = "Estado Esperado (Si falla, genera alerta)",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Sección de Dependencias
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Switch(
                            checked = hasDependencies,
                            onCheckedChange = { hasDependencies = it }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        AppText("Depende de la cercanía a otros objetos", variant = TextVariant.BodyMedium)
                    }

                    if (hasDependencies) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AppSelectField(
                            label = "Objetos Ancla",
                            options = labelToIdMap.keys.toList(),
                            selectedOptions = selectedDeps,
                            onSelectionChange = { selectedDeps = it },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        
                        AppTextField(
                            value = distance,
                            onValueChange = { distance = it },
                            label = "Distancia Máxima (cm)",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AppTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = "Mensaje de alerta (Causa de alerta)",
                        placeholder = "Ej: Se detectó una alfombra peligrosa",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AppTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Descripción normativa (Norma ADA)",
                        placeholder = "Referencia técnica...",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AppTextField(
                        value = suggestionsStr,
                        onValueChange = { suggestionsStr = it },
                        label = "Sugerencias (Sep. por comas)",
                        placeholder = "Ej: Retirar alfombra, fijar al suelo...",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AppTextField(
                        value = score,
                        onValueChange = { score = it },
                        label = "Puntaje de impacto",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            }
        }
    }

    override fun create(values: Map<String, String>): Heuristic {
        val id = values["id"]?.takeIf { it.isNotEmpty() } ?: UUID.randomUUID().toString()
        val name = values["name"] ?: "Global Existence Checks"
        val rulesJson = values["rules"] ?: "[]"
        
        val rules = try {
            json.decodeFromString<List<ExistenceRule>>(rulesJson)
        } catch (e: Exception) {
            emptyList()
        }

        return ExistenceHeuristic(
            id = id,
            name = name,
            rules = rules
        )
    }
}
