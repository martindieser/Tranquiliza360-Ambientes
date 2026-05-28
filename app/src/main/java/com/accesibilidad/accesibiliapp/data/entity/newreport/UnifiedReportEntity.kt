package com.accesibilidad.accesibiliapp.data.entity.newreport

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.accesibilidad.accesibiliapp.data.entity.CategoryEntity

@Entity(
    tableName = "unified_reports",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId")]
)
data class UnifiedReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contentJson: String,
    val categoryId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
