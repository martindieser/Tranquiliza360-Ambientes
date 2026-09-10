package com.accesibilidad.accesibiliapp.data.models

import androidx.room.Embedded
import androidx.room.Relation

data class ProjectWithIssues(
    @Embedded val project: ProjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "projectId"
    )
    val issues: List<AccessibilityIssue>
)