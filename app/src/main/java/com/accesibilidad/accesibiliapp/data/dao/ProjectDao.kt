package com.accesibilidad.accesibiliapp.data.dao

import androidx.room.*
import com.accesibilidad.accesibiliapp.data.models.ProjectEntity
import com.accesibilidad.accesibiliapp.data.models.ProjectWithIssues
import com.accesibilidad.accesibiliapp.data.models.AccessibilityIssue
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

    // Methods for evaluation results (Accessibility Issues)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: AccessibilityIssue)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssues(issues: List<AccessibilityIssue>)

    @Query("DELETE FROM accessibility_issues WHERE projectId = :projectId")
    suspend fun deleteIssuesForProject(projectId: Long)

    @Transaction
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjectsWithIssues(): Flow<List<ProjectWithIssues>>

    @Transaction
    @Query("SELECT * FROM projects WHERE categoryId = :categoryId ORDER BY updatedAt DESC")
    fun getProjectsByCategoryWithIssues(categoryId: Long): Flow<List<ProjectWithIssues>>

    @Transaction
    @Query("SELECT * FROM projects WHERE categoryId IS NULL ORDER BY updatedAt DESC")
    fun getRootProjectsWithIssues(): Flow<List<ProjectWithIssues>>

    @Transaction
    @Query("SELECT * FROM projects WHERE id = :id")
    fun getProjectWithIssuesById(id: Long): Flow<ProjectWithIssues?>
}
