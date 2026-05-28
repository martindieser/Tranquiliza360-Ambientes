package com.accesibilidad.accesibiliapp.vistas.common.recording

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
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small,
                contentColor = Color.White
            ) {
                Text(
                    text = "Inferencia: ${inferenceTime}ms",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (isRecording) {
                Surface(
                    color = Color.Red.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.small,
                    contentColor = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.White, CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "GRABANDO ($recordedCount)",
                            style = MaterialTheme.typography.labelLarge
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
                .padding(bottom = 32.dp),
            containerColor = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.RadioButtonChecked,
                contentDescription = if (isRecording) "Detener" else "Grabar",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
