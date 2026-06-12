package com.accesibilidad.accesibiliapp.data


import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.accesibilidad.accesibiliapp.data.dao.CategoryDao
import com.accesibilidad.accesibiliapp.data.dao.HeuristicDao
import com.accesibilidad.accesibiliapp.data.dao.ProjectDao
import com.accesibilidad.accesibiliapp.data.entity.*
import com.accesibilidad.accesibiliapp.data.entity.ProjectConverters

@Database(
    entities = [
        CategoryEntity::class,
        HeuristicEntity::class,
        ProjectEntity::class,
        AccessibilityIssue::class
    ],
    version = 10,
    exportSchema = false
)
@TypeConverters(ProjectConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun heuristicDao(): HeuristicDao
    abstract fun projectDao(): ProjectDao
}