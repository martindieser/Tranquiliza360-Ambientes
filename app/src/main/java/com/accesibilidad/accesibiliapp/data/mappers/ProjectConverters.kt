package com.accesibilidad.accesibiliapp.data.mappers

import androidx.room.TypeConverter
import com.accesibilidad.accesibiliapp.data.models.Floor
import com.accesibilidad.accesibiliapp.data.models.IssueCategory
import com.accesibilidad.accesibiliapp.data.models.IssueStatus
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

class ProjectConverters {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @TypeConverter
    fun fromFloorList(value: List<Floor>?): String = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toFloorList(value: String): List<Floor> = try { json.decodeFromString(value) } catch (e: Exception) { emptyList() }

    @TypeConverter
    fun fromUUID(value: UUID?): String? = value?.toString()

    @TypeConverter
    fun toUUID(value: String?): UUID? = value?.let { UUID.fromString(it) }

    @TypeConverter
    fun fromInstant(value: Instant?): String? = value?.toString()

    @TypeConverter
    fun toInstant(value: String?): Instant? = value?.let { Instant.parse(it) }

    @TypeConverter
    fun fromCategory(value: IssueCategory?): String? = value?.name

    @TypeConverter
    fun toCategory(value: String?): IssueCategory? = value?.let { IssueCategory.valueOf(it) }

    @TypeConverter
    fun fromStatus(value: IssueStatus?): String? = value?.name

    @TypeConverter
    fun toStatus(value: String?): IssueStatus? = value?.let { IssueStatus.valueOf(it) }

    @TypeConverter
    fun fromStringList(value: List<String>?): String = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toStringList(value: String): List<String> = try { json.decodeFromString(value) } catch (e: Exception) { emptyList() }

    @TypeConverter
    fun fromDoubleList(value: List<Double>?): String = json.encodeToString(value ?: emptyList())

    @TypeConverter
    fun toDoubleList(value: String): List<Double> = try { json.decodeFromString(value) } catch (e: Exception) { emptyList() }
}