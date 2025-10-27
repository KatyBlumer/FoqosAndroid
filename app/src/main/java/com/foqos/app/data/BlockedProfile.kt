package com.foqos.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date
import java.util.UUID

/**
 * Main profile entity - equivalent to iOS BlockedProfiles.swift
 * Represents a blocking profile with apps/domains to block and strategy
 */
@Entity(tableName = "profiles")
@TypeConverters(Converters::class)
data class BlockedProfile(
    @PrimaryKey
    val id: UUID = UUID.randomUUID(),
    
    val name: String,
    
    // Serialized list of package names to block/allow
    val selectedApps: List<String> = emptyList(),
    
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    
    // Strategy ID (matches iOS: "NFCBlockingStrategy", "ManualBlockingStrategy", etc.)
    val blockingStrategyId: String = "NFCBlockingStrategy",
    
    val order: Int = 0,
    
    // Features
    val enableNotifications: Boolean = false,
    val reminderTimeInSeconds: Int? = null,
    val customReminderMessage: String? = null,
    val enableBreaks: Boolean = false,
    val enableStrictMode: Boolean = false,
    val enableAllowMode: Boolean = false,  // If true, selectedApps are ALLOWED, rest blocked
    val enableAllowModeDomains: Boolean = false,
    
    // Physical unlock requirements
    val physicalUnblockNFCTagId: String? = null,
    val physicalUnblockQRCodeId: String? = null,
    
    // Domain blocking (website URLs)
    val domains: List<String>? = null,
    
    // Schedule (serialized as JSON)
    val schedule: BlockedProfileSchedule? = null,
    
    val disableBackgroundStops: Boolean = false
)

/**
 * Session entity - tracks when a profile was active
 * Equivalent to iOS BlockedProfileSession
 */
@Entity(tableName = "sessions")
@TypeConverters(Converters::class)
data class BlockedProfileSession(
    @PrimaryKey
    val id: UUID = UUID.randomUUID(),
    
    val profileId: UUID,
    val startTime: Date = Date(),
    val endTime: Date? = null,
    
    // Tag/QR code that started the session
    val tag: String? = null,
    
    // If true, session was force-started (bypass normal tag requirement)
    val forceStarted: Boolean = false,
    
    // Break tracking
    val breakStartTime: Date? = null,
    val breakEndTime: Date? = null
) {
    val isActive: Boolean
        get() = endTime == null
    
    val isBreakActive: Boolean
        get() = breakStartTime != null && breakEndTime == null
    
    val isBreakAvailable: Boolean
        get() = breakStartTime == null && breakEndTime == null
}

/**
 * Schedule definition for recurring profile activation
 */
data class BlockedProfileSchedule(
    val days: List<DayOfWeek> = emptyList(),
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val endHour: Int = 17,
    val endMinute: Int = 0,
    val updatedAt: Date = Date()
)

enum class DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}

/**
 * Type converters for Room database
 */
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
    fun fromStringList(value: List<String>?): String? {
        return gson.toJson(value)
    }
    
    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    @TypeConverter
    fun fromSchedule(schedule: BlockedProfileSchedule?): String? {
        return gson.toJson(schedule)
    }
    
    @TypeConverter
    fun toSchedule(value: String?): BlockedProfileSchedule? {
        if (value == null) return null
        return gson.fromJson(value, BlockedProfileSchedule::class.java)
    }
}
