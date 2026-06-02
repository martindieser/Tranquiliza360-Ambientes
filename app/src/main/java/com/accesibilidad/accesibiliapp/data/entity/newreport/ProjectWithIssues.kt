package com.accesibilidad.accesibiliapp.data.entity.newreport

import androidx.room.Embedded
import androidx.room.Relation
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity

data class UnifiedIssueWithNodes(
    @Embedded val issue: UnifiedIssueEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "issueId"
    )
    val nodes: List<UnifiedNodeRefEntity>
)

data class ProjectWithIssues(
    @Embedded val project: ProjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "projectId",
        entity = UnifiedIssueEntity::class
    )
    val issues: List<UnifiedIssueWithNodes>
)
