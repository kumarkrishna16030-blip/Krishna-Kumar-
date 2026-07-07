package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val deviceName: String,
    val batteryPercent: Int = 88,
    val isOnline: Boolean = true,
    val totalScreenTimeMinutesToday: Int = 124,
    val maxScreenTimeAllowedMinutes: Int = 180,
    val statusText: String = "Studying"
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val childId: Int = 1,
    val type: String, // "APP_USAGE", "WEB_SURF", "SEARCH", "ALERT"
    val title: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFlagged: Boolean = false,
    val flagReason: String = ""
)

@Entity(tableName = "app_restrictions")
data class AppRestriction(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String,
    val usageMinutesToday: Int = 0,
    val limitMinutesPerDay: Int = 60,
    val isBlocked: Boolean = false
)

@Entity(tableName = "geofences")
data class Geofence(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    val isSafeZone: Boolean = true,
    val isViolated: Boolean = false
)

@Entity(tableName = "parent_sessions")
data class ParentSession(
    @PrimaryKey val email: String,
    val isLoggedIn: Boolean = true,
    val loginTime: Long = System.currentTimeMillis()
)
