package com.accesibilidad.accesibiliapp.vistas.settings.factory

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.heuristicas.ExistenceHeuristic
import com.accesibilidad.accesibiliapp.data.heuristicas.Heuristic
import com.accesibilidad.accesibiliapp.vistas.common.AppSelectField
import com.accesibilidad.accesibiliapp.vistas.common.AppTextField
import java.util.UUID

class ExistenceHeuristicFactory(private val targetOptions: List<String>) : IHeuristicFactory {

    override fun getDefaults(): Map<String, String> = mapOf(
        "id" to "",
        "name" to "", // "name" mapea a HintConstants.AUTOFILL_HINT_NAME en el original
        "desc" to "",
        "targets" to "",
        "scorePresent" to "1.0",
        "scoreMissing" to "0.0"
    )

    @Composable
    override fun FormBody(
        inputValues: Map<String, String>,
        onValueChange: (String, String) -> Unit
    ) {
        HeuristicFormBodyExistence(inputValues, onValueChange, targetOptions)
    }

    override fun create(values: Map<String, String>): Heuristic {
        val id = values["id"]?.takeIf { it.isNotEmpty() } ?: UUID.randomUUID().toString()
        val name = values["name"] ?: ""
        val desc = values["desc"] ?: ""

        // Convertir string CSV a lista, limpiando vacíos
        val targets = values["targets"]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        val scorePresent = values["scorePresent"]?.toFloatOrNull() ?: 1.0f
        val scoreMissing = values["scoreMissing"]?.toFloatOrNull() ?: 0.0f

        return ExistenceHeuristic(
            scorePresent = scorePresent,
            scoreMissing = scoreMissing,
            id = id,
            name = name,
            targets = targets,
            desc = desc
        )
    }
}

@Composable
private fun HeuristicFormBodyExistence(
    inputValues: Map<String, String>,
    onValueChange: (String, String) -> Unit,
    targetOptions: List<String>
) {
    Column {
        // Nombre
        AppTextField(
            value = inputValues["name"] ?: "",
            onValueChange = { onValueChange("name", it) },
            label = "Nombre",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )

        // Descripción
        AppTextField(
            value = inputValues["desc"] ?: "",
            onValueChange = { onValueChange("desc", it) },
            label = "Descripción",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )

        // Targets (Multi-select Dropdown)
        val currentTargetsString = inputValues["targets"] ?: ""
        val selectedTargets = remember(currentTargetsString) {
            currentTargetsString.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        }

        AppSelectField(
            options = targetOptions,
            selectedOptions = selectedTargets,
            onSelectionChange = { newSet ->
                onValueChange("targets", newSet.joinToString(","))
            },
            label = "Objetos",
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // Score Present
        AppTextField(
            value = inputValues["scorePresent"] ?: "",
            onValueChange = { onValueChange("scorePresent", it) },
            label = "Puntaje si presente",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )

        // Score Missing
        AppTextField(
            value = inputValues["scoreMissing"] ?: "",
            onValueChange = { onValueChange("scoreMissing", it) },
            label = "Puntaje si ausente",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )
    }
}
