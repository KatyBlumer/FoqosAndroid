package com.foqos.app.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date
import java.util.UUID

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun fromUUID(uuid: UUID?): String? {
        return uuid?.toString()
    }

    @TypeConverter
    fun toUUID(value: String?): UUID? {
        return value?.let { UUID.fromString(it) }
    }

    @TypeConverter
    fun fromStringList(value: String?): List<String>? {
        if (value == null) return null
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun toStringList(value: List<String>?): String? {
        return gson.toJson(value)
    }

    @TypeConverter
    fun fromSchedule(schedule: String?): BlockedProfileSchedule? {
        if (schedule == null) return null
        return gson.fromJson(schedule, BlockedProfileSchedule::class.java)
    }

    @TypeConverter
    fun toSchedule(schedule: BlockedProfileSchedule?): String? {
        return gson.toJson(schedule)
    }

    @TypeConverter
    fun fromDayOfWeekList(value: String?): List<DayOfWeek>? {
        if (value == null) return null
        val listType = object : TypeToken<List<DayOfWeek>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun toDayOfWeekList(value: List<DayOfWeek>?): String? {
        return gson.toJson(value)
    }
}
