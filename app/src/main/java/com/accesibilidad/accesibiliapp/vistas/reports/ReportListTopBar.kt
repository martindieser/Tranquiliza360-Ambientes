package com.accesibilidad.accesibiliapp.vistas.reports

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.accesibilidad.accesibiliapp.vistas.common.AppTopBar

@Composable
internal fun ReportListTopBar(
    title: String,
    canNavigateBack: Boolean,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCameraClick: () -> Unit
) {
    AppTopBar(
        title = title,
        onBack = if (canNavigateBack) onBackClick else null,
        actions = {
            if (!canNavigateBack) {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Configuración")
                }
            }
            IconButton(onClick = onCameraClick) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Capturar")
            }
        }
    )
}