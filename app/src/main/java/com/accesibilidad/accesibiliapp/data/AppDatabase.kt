package com.accesibilidad.accesibiliapp.data


import androidx.room.Database
import androidx.room.RoomDatabase
import com.accesibilidad.accesibiliapp.data.dao.CategoryDao
import com.accesibilidad.accesibiliapp.data.dao.HeuristicDao
import com.accesibilidad.accesibiliapp.data.dao.ProjectDao
import com.accesibilidad.accesibiliapp.data.dao.ReportDao
import com.accesibilidad.accesibiliapp.data.dao.UnifiedReportDao
import com.accesibilidad.accesibiliapp.data.entity.*
import com.accesibilidad.accesibiliapp.data.entity.newreport.*

@Database(
    entities = [
        CategoryEntity::class,
        HeuristicEntity::class,
        ReportMetadata::class,
        Issue::class,
        Barrier::class,
        ProjectEntity::class,
        UnifiedReportEntity::class,
        UnifiedIssueEntity::class,
        UnifiedNodeRefEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun heuristicDao(): HeuristicDao
    abstract fun reportDao(): ReportDao
    abstract fun projectDao(): ProjectDao
    abstract fun unifiedReportDao(): UnifiedReportDao
}