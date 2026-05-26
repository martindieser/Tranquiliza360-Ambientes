package com.accesibilidad.accesibiliapp.data.dao

import androidx.room.*
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Upsert
    suspend fun upsertProject(project: ProjectEntity): Long

    @Query("SELECT * FROM projects WHERE id = :id")
    fun getProjectById(id: Long): Flow<ProjectEntity?>

    @Query("SELECT * FROM projects WHERE externalId = :externalId")
    suspend fun getProjectByExternalId(externalId: String): ProjectEntity?

    @Query("SELECT * FROM projects WHERE categoryId = :categoryId ORDER BY updatedAt DESC")
    fun getProjectsByCategoryId(categoryId: Long): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE categoryId IS NULL ORDER BY updatedAt DESC")
    fun getRootProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Delete
    suspend fun deleteProject(project: ProjectEntity)
}
