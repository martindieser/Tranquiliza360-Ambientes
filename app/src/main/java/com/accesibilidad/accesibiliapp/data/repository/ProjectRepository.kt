package com.accesibilidad.accesibiliapp.data.repository

import com.accesibilidad.accesibiliapp.data.dao.ProjectDao
import com.accesibilidad.accesibiliapp.data.entity.ProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun getAllProjects(): Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    fun getProjectsByCategoryId(categoryId: Long?): Flow<List<ProjectEntity>> {
        return if (categoryId == null) {
            projectDao.getRootProjects()
        } else {
            projectDao.getProjectsByCategoryId(categoryId)
        }
    }

    fun getProjectById(id: Long): Flow<ProjectEntity?> = projectDao.getProjectById(id)

    suspend fun saveProjectFromJson(contentJson: String, categoryId: Long? = null): Long? = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("ProjectRepository", "Guardando proyecto desde JSON: $contentJson")
            val jsonElement = json.parseToJsonElement(contentJson).jsonObject
            val externalId = jsonElement["id"]?.jsonPrimitive?.content ?: "unknown"
            val name = jsonElement["name"]?.jsonPrimitive?.content ?: "Untitled Project"

            // Buscar si ya existe por externalId
            val existingProject = projectDao.getProjectByExternalId(externalId)
            
            val projectEntity = if (existingProject != null) {
                existingProject.copy(
                    name = name,
                    contentJson = contentJson,
                    categoryId = categoryId ?: existingProject.categoryId,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                ProjectEntity(
                    externalId = externalId,
                    name = name,
                    contentJson = contentJson,
                    categoryId = categoryId
                )
            }
            
            projectDao.upsertProject(projectEntity)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteProject(project: ProjectEntity) = withContext(Dispatchers.IO) {
        projectDao.deleteProject(project)
    }
}
