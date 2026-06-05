package com.accesibilidad.accesibiliapp.data.entity

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.Contextual
import java.time.Instant
import java.util.UUID

@Serializable
enum class IssueCategory(val label: String) {
    RISKY_ITEM("Risky Item"),
    LACK_OF_ASSISTIVE("Lack of Assistive Item"),
    OBJECT_DIMENSION("Object Dimension"),
    OBJECT_POSITION("Object Position")
}

@Serializable
enum class IssueStatus {
    ACTIVE,
    CANCELLED,
    RESOLVED
}

/**
 * Representa un hallazgo de accesibilidad.
 * Actúa como modelo de dominio y entidad de Room.
 */
@Serializable
@Entity(
    tableName = "accessibility_issues",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class AccessibilityIssue @RequiresApi(Build.VERSION_CODES.O) constructor(
    @PrimaryKey 
    @Contextual
    val identifier: UUID = UUID.randomUUID(),
    
    var projectId: Long = 0, // Enlace con el proyecto en la DB
    
    @Contextual
    val timestamp: Instant = Instant.now(),
    
    val category: IssueCategory,
    val status: IssueStatus = IssueStatus.ACTIVE,

    val sourceObjectId: String?,        // ID del mueble/objeto original

    // Datos de la Infracción (Lógica)
    val violationLabel: String,         // Ej: "LOW", "HIGH"
    val requirementType: String,        // Ej: "Dim_Height"
    val messageTemplate: String,        // Ej: "The bed is too XXX!"
    val referenceValuesInches: List<Double>,
    val referenceValuesCm: List<Double>,

    // Datos de Visualización (UI)
    val shortDescription: String,       // Ej: "The bed is too LOW!"
    val longDescription: String,        // Descripción completa con normas ADA
    val fixSuggestions: List<String>,   // Lista de consejos
    val affectedCommunities: List<String>, // Ej: ["Wheelchair Users", "Seniors"]
    
    val score: Float
)
