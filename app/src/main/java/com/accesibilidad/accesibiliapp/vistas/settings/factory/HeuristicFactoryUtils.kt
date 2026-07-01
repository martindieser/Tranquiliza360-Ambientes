package com.accesibilidad.accesibiliapp.vistas.settings.factory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.vistas.common.*
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

/**
 * Componentes comunes para las fábricas de heurísticas.
 */
object HeuristicFactoryUtils {

    @Composable
    fun HeuristicHeader(
        title: String,
        onAddClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppText(title, variant = TextVariant.TitleSmall)
            AppButton(
                onClick = onAddClick,
                variant = ButtonVariant.Text,
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                AppText("Agregar", variant = TextVariant.LabelLarge)
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    }

    @Composable
    fun RuleItemRow(
        title: String,
        subtitle: String,
        description: String? = null,
        subtitleColor: Color = AppTheme.colors.material.primary,
        icon: ImageVector = Icons.Default.Info,
        onClick: () -> Unit,
        onDelete: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppTheme.colors.material.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                AppText(text = title, variant = TextVariant.TitleMedium)
                AppText(
                    text = subtitle,
                    variant = TextVariant.LabelSmall,
                    color = subtitleColor
                )
                description?.takeIf { it.isNotEmpty() }?.let {
                    AppText(
                        text = it,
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
    fun CommonRuleFields(
        message: String,
        onMessageChange: (String) -> Unit,
        description: String,
        onDescriptionChange: (String) -> Unit,
        suggestions: String,
        onSuggestionsChange: (String) -> Unit,
        score: String,
        onScoreChange: (String) -> Unit
    ) {
        AppTextField(
            value = message,
            onValueChange = onMessageChange,
            label = "Mensaje de alerta (Causa de alerta)",
            placeholder = "Ej: Se detectó una alfombra peligrosa",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        AppTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = "Descripción normativa (Norma ADA)",
            placeholder = "Referencia técnica...",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        AppTextField(
            value = suggestions,
            onValueChange = onSuggestionsChange,
            label = "Sugerencias (Sep. por comas)",
            placeholder = "Ej: Retirar alfombra, fijar al suelo...",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        AppTextField(
            value = score,
            onValueChange = onScoreChange,
            label = "Puntaje de impacto",
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        )
    }

    @Composable
    fun DependencyConfigurationFields(
        hasDependencies: Boolean,
        onHasDependenciesChange: (Boolean) -> Unit,
        selectedDeps: Set<String>,
        onSelectedDepsChange: (Set<String>) -> Unit,
        distance: String,
        onDistanceChange: (String) -> Unit,
        allCatalogOptions: List<String>
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Switch(
                checked = hasDependencies,
                onCheckedChange = onHasDependenciesChange
            )
            Spacer(modifier = Modifier.width(12.dp))
            AppText("Depende de la cercanía a otros objetos", variant = TextVariant.BodyMedium)
        }

        if (hasDependencies) {
            Spacer(modifier = Modifier.height(8.dp))
            AppSelectField(
                label = "Objetos Ancla",
                options = allCatalogOptions,
                selectedOptions = selectedDeps,
                onSelectionChange = onSelectedDepsChange,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            
            AppTextField(
                value = distance,
                onValueChange = onDistanceChange,
                label = "Distancia Máxima (cm)",
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
        }
    }
}