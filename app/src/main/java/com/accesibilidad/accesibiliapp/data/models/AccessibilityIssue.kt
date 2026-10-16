package com.accesibilidad.accesibiliapp.data.models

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
enum class IssueStatus {
    ACTIVE,
    CANCELLED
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
    
    val status: IssueStatus = IssueStatus.ACTIVE,

    val sourceObjectId: String?,        // ID del mueble/objeto original

    val messageTemplate: String,        // Ej: "The bed is too short (15.0 in)!"
    val longDescription: String,        // Descripción completa con normas ADA
    val fixSuggestions: List<String>,   // Lista de consejos
    
    val score: Float
)
