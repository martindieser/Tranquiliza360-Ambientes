package com.accesibilidad.accesibiliapp.data.dao

import androidx.room.*
import com.accesibilidad.accesibiliapp.data.entity.newreport.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UnifiedReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: UnifiedReportEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: UnifiedIssueEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNodeRef(nodeRef: UnifiedNodeRefEntity)

    @Transaction
    @Query("SELECT * FROM unified_reports ORDER BY createdAt DESC")
    fun getAllReports(): Flow<List<UnifiedReportWithDetails>>

    @Transaction
    @Query("SELECT * FROM unified_reports WHERE categoryId = :categoryId ORDER BY createdAt DESC")
    fun getReportsByCategory(categoryId: Long): Flow<List<UnifiedReportWithDetails>>

    @Transaction
    @Query("SELECT * FROM unified_reports WHERE categoryId IS NULL ORDER BY createdAt DESC")
    fun getRootReports(): Flow<List<UnifiedReportWithDetails>>

    @Transaction
    @Query("SELECT * FROM unified_reports WHERE id = :id")
    fun getReportById(id: Long): Flow<UnifiedReportWithDetails?>

    @Delete
    suspend fun deleteReport(report: UnifiedReportEntity)
}
