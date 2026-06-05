package com.accesibilidad.accesibiliapp.data.repository

import com.accesibilidad.accesibiliapp.data.dao.ProjectDao
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import com.accesibilidad.accesibiliapp.data.entity.AccessibilityIssue
import com.accesibilidad.accesibiliapp.data.entity.ProjectWithIssues
import com.accesibilidad.accesibiliapp.data.entity.ProjectData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    fun getAllProjectsWithIssues(): Flow<List<ProjectWithIssues>> = projectDao.getAllProjectsWithIssues()

    fun getProjectsByCategoryId(categoryId: Long?): Flow<List<ProjectEntity>> {
        return if (categoryId == null) {
            projectDao.getRootProjects()
        } else {
            projectDao.getProjectsByCategoryId(categoryId)
        }
    }

    fun getProjectsWithIssuesByCategoryId(categoryId: Long?): Flow<List<ProjectWithIssues>> {
        return if (categoryId == null) {
            projectDao.getRootProjectsWithIssues()
        } else {
            projectDao.getProjectsByCategoryWithIssues(categoryId)
        }
    }

    fun getProjectById(id: Long): Flow<ProjectEntity?> = projectDao.getProjectById(id)

    fun getProjectWithIssuesById(id: Long): Flow<ProjectWithIssues?> = projectDao.getProjectWithIssuesById(id)

    suspend fun saveProjectFromJson(contentJson: String, categoryId: Long? = null, overrideName: String? = null): Long? = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("ProjectRepository", "Guardando proyecto desde JSON: $contentJson")
            val projectData = json.decodeFromString<ProjectData>(contentJson)
            val externalId = projectData.id
            val name = overrideName ?: projectData.name

            // Buscar si ya existe por externalId
            val existingProject = projectDao.getProjectByExternalId(externalId)
            
            val projectEntity = if (existingProject != null) {
                existingProject.copy(
                    name = name,
                    floors = projectData.floors,
                    activeFloorId = projectData.activeFloorId,
                    categoryId = categoryId ?: existingProject.categoryId,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                ProjectEntity(
                    externalId = externalId,
                    name = name,
                    floors = projectData.floors,
                    activeFloorId = projectData.activeFloorId,
                    categoryId = categoryId
                )
            }
            
            val resultId = projectDao.upsertProject(projectEntity)
            // Si resultId es -1, Room hizo un UPDATE. En ese caso devolvemos el ID del proyecto que ya existía.
            // Si es > 0, es el ID generado por el nuevo INSERT.
            if (resultId == -1L) existingProject?.id else resultId
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateProjectName(id: Long, name: String) = withContext(Dispatchers.IO) {
        try {
            val project = projectDao.getProjectById(id).firstOrNull()
            if (project != null) {
                projectDao.upsertProject(project.copy(name = name, updatedAt = System.currentTimeMillis()))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun saveEvaluationResults(
        projectId: Long,
        issues: List<AccessibilityIssue>
    ) = withContext(Dispatchers.IO) {
        // First, clear old issues for this project
        projectDao.deleteIssuesForProject(projectId)

        // Assign projectId to each issue and save them
        val issuesToSave = issues.map { it.copy(projectId = projectId) }
        projectDao.insertIssues(issuesToSave)
    }

    suspend fun deleteProject(project: ProjectEntity) = withContext(Dispatchers.IO) {
        projectDao.deleteProject(project)
    }
}
