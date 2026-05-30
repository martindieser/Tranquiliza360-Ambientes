package com.accesibilidad.accesibiliapp.vistas.reports.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.accesibilidad.accesibiliapp.data.entity.newreport.UnifiedReportWithDetails
import com.accesibilidad.accesibiliapp.vistas.common.AppCard
import com.accesibilidad.accesibiliapp.vistas.common.AppText
import com.accesibilidad.accesibiliapp.vistas.common.CardVariant
import com.accesibilidad.accesibiliapp.vistas.common.TextVariant
import java.text.SimpleDateFormat
import java.util.*

import com.accesibilidad.accesibiliapp.vistas.tokens.AppTheme

@Composable
fun UnifiedReportItem(
    reportWithDetails: UnifiedReportWithDetails,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(reportWithDetails.report.createdAt) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(reportWithDetails.report.createdAt))
    }

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        variant = CardVariant.Elevated
    ) {
        Row(
            modifier = Modifier
                .padding(AppTheme.spacing.medium)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = AppTheme.colors.material.primary
                )
                Spacer(modifier = Modifier.width(AppTheme.spacing.medium))
                Column {
                    AppText(
                        text = reportWithDetails.report.name,
                        variant = TextVariant.TitleMedium
                    )
                    AppText(
                        text = "$dateStr - ${reportWithDetails.issues.size} incidencias",
                        variant = TextVariant.BodySmall,
                        color = AppTheme.colors.material.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Borrar",
                    tint = AppTheme.colors.material.error
                )
            }
        }
    }
}
