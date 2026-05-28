package com.accesibilidad.accesibiliapp.data.entity.newreport

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "unified_issues",
    foreignKeys = [
        ForeignKey(
            entity = UnifiedReportEntity::class,
            parentColumns = ["id"],
            childColumns = ["reportId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("reportId")]
)
data class UnifiedIssueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    val originalIssueId: String, // UUID from GraphIssue
    val type: String,
    val description: String,
    val fixSuggestion: String,
    val warningText: String,
    val ruleId: String,
    val score: Float
)
