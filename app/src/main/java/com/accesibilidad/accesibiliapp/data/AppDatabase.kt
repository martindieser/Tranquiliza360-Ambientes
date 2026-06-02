package com.accesibilidad.accesibiliapp.data


import androidx.room.Database
import androidx.room.RoomDatabase
import com.accesibilidad.accesibiliapp.data.dao.CategoryDao
import com.accesibilidad.accesibiliapp.data.dao.HeuristicDao
import com.accesibilidad.accesibiliapp.data.dao.ProjectDao
import com.accesibilidad.accesibiliapp.data.entity.*
import com.accesibilidad.accesibiliapp.data.entity.newreport.*

@Database(
    entities = [
        CategoryEntity::class,
        HeuristicEntity::class,
        ProjectEntity::class,
        UnifiedIssueEntity::class,
        UnifiedNodeRefEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun heuristicDao(): HeuristicDao
    abstract fun projectDao(): ProjectDao
}