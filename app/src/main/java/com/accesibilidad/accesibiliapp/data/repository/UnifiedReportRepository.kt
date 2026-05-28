package com.accesibilidad.accesibiliapp.data.repository

import com.accesibilidad.accesibiliapp.data.dao.UnifiedReportDao
import com.accesibilidad.accesibiliapp.data.entity.graph.GraphIssue
import com.accesibilidad.accesibiliapp.data.entity.newreport.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnifiedReportRepository @Inject constructor(
    private val unifiedReportDao: UnifiedReportDao
) {

    fun getAllReports(): Flow<List<UnifiedReportWithDetails>> = unifiedReportDao.getAllReports()

    fun getReportsByCategory(categoryId: Long?): Flow<List<UnifiedReportWithDetails>> {
        return if (categoryId == null) {
            unifiedReportDao.getRootReports()
        } else {
            unifiedReportDao.getReportsByCategory(categoryId)
        }
    }

    fun getReportById(id: Long): Flow<UnifiedReportWithDetails?> = unifiedReportDao.getReportById(id)

    suspend fun saveUnifiedReport(
        name: String,
        contentJson: String,
        categoryId: Long?,
        issues: List<GraphIssue>
    ): Long = withContext(Dispatchers.IO) {
        val reportId = unifiedReportDao.insertReport(
            UnifiedReportEntity(
                name = name,
                contentJson = contentJson,
                categoryId = categoryId
            )
        )

        issues.forEach { graphIssue ->
            val issueId = unifiedReportDao.insertIssue(
                UnifiedIssueEntity(
                    reportId = reportId,
                    originalIssueId = graphIssue.id,
                    type = graphIssue.type,
                    description = graphIssue.desc,
                    fixSuggestion = graphIssue.fix,
                    warningText = graphIssue.warning,
                    ruleId = graphIssue.ruleId,
                    score = graphIssue.score
                )
            )

            graphIssue.nodeBarriers.forEach { nodeId ->
                unifiedReportDao.insertNodeRef(
                    UnifiedNodeRefEntity(
                        issueId = issueId,
                        nodeId = nodeId
                    )
                )
            }
        }

        reportId
    }

    suspend fun deleteReport(report: UnifiedReportEntity) = withContext(Dispatchers.IO) {
        unifiedReportDao.deleteReport(report)
    }
}
