package com.accesibilidad.accesibiliapp.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(
    tableName = "projects",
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
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val externalId: String, // El ID que viene en el JSON de Svelte
    val name: String,
    val floors: List<Floor> = emptyList(),
    val activeFloorId: String? = null,
    val categoryId: Long? = null, // New field to group by category
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toProjectDataJson(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        val projectData = ProjectData(
            id = externalId,
            name = name,
            floors = floors,
            activeFloorId = activeFloorId,
            createdAt = dateFormat.format(Date(createdAt)),
            updatedAt = dateFormat.format(Date(updatedAt))
        )
        return Json { encodeDefaults = true }.encodeToString(projectData)
    }
}
