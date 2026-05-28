package com.accesibilidad.accesibiliapp.data.entity.newreport

import androidx.room.Embedded
import androidx.room.Relation

data class UnifiedIssueWithNodes(
    @Embedded val issue: UnifiedIssueEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "issueId"
    )
    val nodes: List<UnifiedNodeRefEntity>
)

data class UnifiedReportWithDetails(
    @Embedded val report: UnifiedReportEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "reportId",
        entity = UnifiedIssueEntity::class
    )
    val issues: List<UnifiedIssueWithNodes>
)
