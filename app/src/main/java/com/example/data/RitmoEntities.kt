package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val dateIso: String = DateUtils.todayIso(),
    val isRestDay: Boolean = false,
    val durationSeconds: Int = 0,
    val pleasureRating: Int = 0, // 1..10 for sessions, 0 for rest days
    val contentType: String = "",
    val location: String = "",
    val moodBefore: String = "",
    val moodAfter: String = "",
    val tagsCsv: String = "",
    val notes: String = "",
    val photoPath: String? = null,
    val xpEarned: Int = 0
)

@Entity(tableName = "custom_tags")
data class CustomTag(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // "CONTENT", "LOCATION", "TAG"
    val label: String
)

@Entity(tableName = "vault_media")
data class VaultMedia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryId: Long? = null,
    val filePath: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val dateIso: String = DateUtils.todayIso()
)

@Entity(tableName = "achievements")
data class AchievementRecord(
    @PrimaryKey val id: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "mission_progress")
data class MissionRecord(
    @PrimaryKey val key: String, // "${missionId}_${periodKey}"
    val missionId: String,
    val periodKey: String,
    val progress: Int = 0,
    val claimed: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 0,
    val weatherCoins: Int = 25,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val streakFreezes: Int = 1,
    val lastLoggedDateIso: String? = null,
    val themeId: String = "aurora",
    val unlockedThemesCsv: String = "aurora",
    val notificationMode: String = "DISCREET", // "DISCREET" | "HUMOR"
    val notificationsEnabled: Boolean = false,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 30,
    val pinHash: String? = null,
    val hideInRecents: Boolean = true,
    val monthlyRestGoal: Int = 6,
    val cityName: String = "Ciudad de México",
    val latitude: Double = 19.4326,
    val longitude: Double = -99.1332,
    val useDeviceLocation: Boolean = false,
    val lastWeatherTemp: Double = 21.0,
    val lastWeatherCode: Int = 1,
    val lastWeatherIsDay: Boolean = true,
    val lastWeatherWind: Double = 9.5,
    val lastWeatherHumidity: Int = 52,
    val lastWeatherUpdatedAt: Long = 0L,
    val weatherOverride: String? = null, // null = real, else "sunny"|"rain"|"storm"|"snow"|"sunset"|"night"|"cloudy"
    val townEnergy: Int = 0,
    val townLevel: Int = 1,
    val orbsCollected: Int = 0,
    val cloudsPopped: Int = 0,
    val statsOpenDaysCsv: String = "",
    val wrappedOpens: Int = 0,
    val lastBackupAtMillis: Long = 0L,
    val timerUsedCount: Int = 0
)
