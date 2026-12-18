package com.akira.rider.core.data.db.converters

import androidx.room.TypeConverter
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromInstant(value: Long?): Instant? = value?.let { Instant.fromEpochMilliseconds(it) }

    @TypeConverter
    fun toInstant(value: Instant?): Long? = value?.toEpochMilliseconds()

    @TypeConverter
    fun fromLocalDateTime(value: Long?): LocalDateTime? = value?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.currentSystemDefault()) }

    @TypeConverter
    fun toLocalDateTime(value: LocalDateTime?): Long? = value?.toInstant(TimeZone.currentSystemDefault())?.toEpochMilliseconds()

    @TypeConverter
    fun fromStringList(value: String?): List<String> = value?.let { json.decodeFromString(it) } ?: emptyList()

    @TypeConverter
    fun toStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun fromIntList(value: String?): List<Int> = value?.let { json.decodeFromString(it) } ?: emptyList()

    @TypeConverter
    fun toIntList(value: List<Int>): String = json.encodeToString(value)

    @TypeConverter
    fun fromFloatList(value: String?): List<Float> = value?.let { json.decodeFromString(it) } ?: emptyList()

    @TypeConverter
    fun toFloatList(value: List<Float>): String = json.encodeToString(value)

    @TypeConverter
    fun fromBoolean(value: Int?): Boolean? = value?.let { it != 0 }

    @TypeConverter
    fun toBoolean(value: Boolean?): Int? = value?.let { if (it) 1 else 0 }
}