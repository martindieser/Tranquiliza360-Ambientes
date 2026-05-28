package com.accesibilidad.accesibiliapp.data.entity.newreport

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "unified_node_refs",
    foreignKeys = [
        ForeignKey(
            entity = UnifiedIssueEntity::class,
            parentColumns = ["id"],
            childColumns = ["issueId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("issueId")]
)
data class UnifiedNodeRefEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val issueId: Long,
    val nodeId: String // ID of object in 3D scene
)
