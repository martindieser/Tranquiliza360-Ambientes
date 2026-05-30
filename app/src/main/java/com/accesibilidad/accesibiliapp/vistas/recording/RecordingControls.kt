package com.accesibilidad.accesibiliapp.vistas.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun RecordingControls(
    inferenceTime: Long,
    isRecording: Boolean,
    onRecordingToggle: () -> Unit,
    recordedCount: Int
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Panel Superior (Info)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppTheme.spacing.medium)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small,
                contentColor = Color.White
            ) {
                AppText(
                    text = "Inferencia: ${inferenceTime}ms",
                    modifier = Modifier.padding(horizontal = AppTheme.spacing.listSpacing, vertical = AppTheme.spacing.tiny),
                    variant = TextVariant.LabelLarge
                )
            }

            if (isRecording) {
                Surface(
                    color = Color.Red.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.small,
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AppTheme.spacing.listSpacing, vertical = AppTheme.spacing.tiny),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(AppTheme.spacing.small)
                                .background(Color.White, CircleShape)
                        )
                        Spacer(Modifier.width(AppTheme.spacing.small))
                        AppText(
                            text = "GRABANDO ($recordedCount)",
                            variant = TextVariant.LabelLarge
                        )
                    }
                }
            }
        }

        // 2. Botón de Grabación (Abajo Centro)
        FloatingActionButton(
            onClick = onRecordingToggle,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = AppTheme.spacing.xlarge),
            containerColor = if (isRecording) Color.Red else AppTheme.colors.material.primary,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.RadioButtonChecked,
                contentDescription = if (isRecording) "Detener" else "Grabar",
                modifier = Modifier.size(AppTheme.spacing.xlarge)
            )
        }
    }
}
