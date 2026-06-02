package com.accesibilidad.accesibiliapp.data.entity.newreport

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity

@Entity(
    tableName = "unified_issues",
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
data class UnifiedIssueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val originalIssueId: String, // UUID from GraphIssue
    val type: String,
    val description: String,
    val fixSuggestion: String,
    val warningText: String,
    val ruleId: String,
    val score: Float
)
