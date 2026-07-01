package com.accesibilidad.accesibiliapp.vistas.settings.factory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.heuristicas.PositionalHeuristic
import com.accesibilidad.accesibiliapp.data.heuristicas.PositionalRule
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.vistas.common.*
import com.accesibilidad.accesibiliapp.vistas.settings.components.DeleteHeuristicDialog
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class PositionalHeuristicFactory(private val labelToIdMap: Map<String, String>) : IHeuristicFactory {

    private val json = Json { ignoreUnknownKeys = true }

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
                json.decodeFromString<List<PositionalRule>>(rulesJson)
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
            
            HeuristicFactoryUtils.HeuristicHeader(
                title = "Rúbricas incluidas:",
                onAddClick = { showAddDialog = true }
            )

            rules.forEachIndexed { index, rule ->
                val uiName = getLabelForId(rule.targetCatalogId)
                val refStr = if (rule.comparison.lowercase() == "between") {
                    "${rule.referenceValuesCm.getOrNull(0)} - ${rule.referenceValuesCm.getOrNull(1)} cm"
                } else {
                    "${rule.referenceValuesCm.getOrNull(0)} cm"
                }
                val depStr = if (rule.dependencies.isNotEmpty()) {
                    " (Cerca de: ${rule.dependencies.joinToString(", ") { getLabelForId(it) }} a <= ${rule.maxDistanceCm} cm)"
                } else {
                    ""
                }

                HeuristicFactoryUtils.RuleItemRow(
                    title = uiName,
                    subtitle = "Elevación (${rule.comparison}): $refStr$depStr",
                    description = rule.messageTemplate,
                    onClick = { editingRuleIndex = index },
                    onDelete = { deletingRuleIndex = index }
                )
                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), thickness = 0.5.dp)
            }

            if (rules.isEmpty()) {
                AppText(
                    text = "No hay reglas de posición. Presiona 'Agregar' para añadir una.",
                    variant = TextVariant.BodySmall,
                    color = AppTheme.colors.material.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            }

            editingRuleIndex?.let { index ->
                EditPositionalRuleDialog(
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

            deletingRuleIndex?.let { index ->
                DeleteHeuristicDialog(
                    heuristicName = getLabelForId(rules[index].targetCatalogId),
                    onDismiss = { deletingRuleIndex = null },
                    onConfirm = {
                        val newRules = rules.toMutableList().apply { removeAt(index) }
                        onValueChange("rules", json.encodeToString(newRules))
                        deletingRuleIndex = null
                    }
                )
            }

            if (showAddDialog) {
                EditPositionalRuleDialog(
                    rule = PositionalRule("", "Pos_Height", "Between", listOf(40.0, 120.0), "La elevación es XXX!", dependencies = emptyList(), maxDistanceCm = 100.0),
                    isNew = true,
                    targetOptions = labelToIdMap.keys.toList(),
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
    private fun EditPositionalRuleDialog(
        rule: PositionalRule,
        isNew: Boolean,
        targetOptions: List<String>,
        onDismiss: () -> Unit,
        onSave: (PositionalRule) -> Unit
    ) {
        val initialName = if (isNew) "" else getLabelForId(rule.targetCatalogId)
        
        var selectedItem by remember { mutableStateOf(initialName) }
        var comparison by remember { mutableStateOf(rule.comparison) }
        var val1 by remember { mutableStateOf(rule.referenceValuesCm.getOrNull(0)?.toString() ?: "0.0") }
        var val2 by remember { mutableStateOf(rule.referenceValuesCm.getOrNull(1)?.toString() ?: "0.0") }
        
        var message by remember { mutableStateOf(rule.messageTemplate) }
        var description by remember { mutableStateOf(rule.description) }
        var suggestionsStr by remember { mutableStateOf(rule.fixSuggestions.joinToString(", ")) }
        var score by remember { mutableStateOf(rule.score.toString()) }
        
        var hasDependencies by remember { mutableStateOf(rule.dependencies.isNotEmpty()) }
        var selectedDeps by remember { 
            mutableStateOf(rule.dependencies.map { getLabelForId(it) }.toSet()) 
        }
        var distance by remember { mutableStateOf(rule.maxDistanceCm.toString()) }

        AppDialogScaffold(
            title = if (isNew) "Nueva Regla de Posición" else "Editar Regla: $initialName",
            onDismiss = onDismiss,
            confirmButton = {
                AppButton(variant = ButtonVariant.Text, onClick = {
                    if (!isNew || selectedItem.isNotEmpty()) {
                        val realId = labelToIdMap[selectedItem] ?: rule.targetCatalogId
                        val refValues = if (comparison.lowercase() == "between") {
                            listOf(val1.toDoubleOrNull() ?: 0.0, val2.toDoubleOrNull() ?: 0.0)
                        } else {
                            listOf(val1.toDoubleOrNull() ?: 0.0)
                        }
                        val depIds = if (hasDependencies) selectedDeps.mapNotNull { labelToIdMap[it] } else emptyList()
                        val maxDistance = if (hasDependencies) distance.toDoubleOrNull() ?: 100.0 else 100.0

                        val updatedRule = rule.copy(
                            targetCatalogId = realId,
                            comparison = comparison,
                            referenceValuesCm = refValues,
                            messageTemplate = message,
                            description = description,
                            fixSuggestions = suggestionsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            score = score.toFloatOrNull() ?: rule.score,
                            dependencies = depIds,
                            maxDistanceCm = maxDistance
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
                if (isNew) {
                    AppSelectField(
                        options = targetOptions,
                        selectedOption = selectedItem,
                        onOptionSelected = { selectedItem = it },
                        label = "Seleccionar Objeto del Catálogo",
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                AppSelectField(
                    options = listOf("Between", "LessThan", "GreaterThan"),
                    selectedOption = comparison,
                    onOptionSelected = { comparison = it },
                    label = "Tipo de Comparación",
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    AppTextField(
                        value = val1,
                        onValueChange = { val1 = it },
                        label = if (comparison.lowercase() == "between") "Min (cm)" else "Valor (cm)",
                        modifier = Modifier.weight(1f).padding(4.dp)
                    )
                    if (comparison.lowercase() == "between") {
                        AppTextField(
                            value = val2,
                            onValueChange = { val2 = it },
                            label = "Max (cm)",
                            modifier = Modifier.weight(1f).padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sección de Dependencias
                HeuristicFactoryUtils.DependencyConfigurationFields(
                    hasDependencies = hasDependencies,
                    onHasDependenciesChange = { hasDependencies = it },
                    selectedDeps = selectedDeps,
                    onSelectedDepsChange = { selectedDeps = it },
                    distance = distance,
                    onDistanceChange = { distance = it },
                    allCatalogOptions = labelToIdMap.keys.toList()
                )

                Spacer(modifier = Modifier.height(16.dp))

                HeuristicFactoryUtils.CommonRuleFields(
                    message = message,
                    onMessageChange = { message = it },
                    description = description,
                    onDescriptionChange = { description = it },
                    suggestions = suggestionsStr,
                    onSuggestionsChange = { suggestionsStr = it },
                    score = score,
                    onScoreChange = { score = it }
                )
            }
        }
    }

    override fun create(values: Map<String, String>): Heuristic {
        val id = values["id"]?.takeIf { it.isNotEmpty() } ?: UUID.randomUUID().toString()
        val name = values["name"] ?: "Global Positional Checks"
        val rulesJson = values["rules"] ?: "[]"
        val rules = try {
            json.decodeFromString<List<PositionalRule>>(rulesJson)
        } catch (e: Exception) {
            emptyList()
        }

        return PositionalHeuristic(id = id, name = name, rules = rules)
    }
}