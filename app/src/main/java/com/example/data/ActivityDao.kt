package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    // Child Profile Queries
    @Query("SELECT * FROM child_profiles WHERE id = :id LIMIT 1")
    fun getChildProfile(id: Int): Flow<ChildProfile?>

    @Query("SELECT * FROM child_profiles ORDER BY id ASC")
    fun getAllChildProfiles(): Flow<List<ChildProfile>>

    @Query("SELECT * FROM child_profiles WHERE id = :id LIMIT 1")
    suspend fun getChildProfileDirect(id: Int): ChildProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChildProfile(profile: ChildProfile)

    // Activity Logs Queries
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllActivities(): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs WHERE isFlagged = 1 ORDER BY timestamp DESC")
    fun getFlaggedActivities(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(log: ActivityLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(logs: List<ActivityLog>)

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteActivityById(id: Int)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAllActivities()

    // App restrictions Queries
    @Query("SELECT * FROM app_restrictions ORDER BY appName ASC")
    fun getAppRestrictions(): Flow<List<AppRestriction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppRestriction(restriction: AppRestriction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppRestrictions(restrictions: List<AppRestriction>)

    @Query("UPDATE app_restrictions SET isBlocked = :blocked WHERE packageName = :packageName")
    suspend fun updateAppBlockedStatus(packageName: String, blocked: Boolean)

    @Query("UPDATE app_restrictions SET limitMinutesPerDay = :limitMinutes WHERE packageName = :packageName")
    suspend fun updateAppLimitMinutes(packageName: String, limitMinutes: Int)

    // Geofences Queries
    @Query("SELECT * FROM geofences ORDER BY id ASC")
    fun getGeofences(): Flow<List<Geofence>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeofence(geofence: Geofence)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeofences(geofences: List<Geofence>)

    @Query("UPDATE geofences SET isViolated = :isViolated WHERE id = :id")
    suspend fun updateGeofenceViolation(id: Int, isViolated: Boolean)

    // Parent Session Queries
    @Query("SELECT * FROM parent_sessions ORDER BY loginTime DESC LIMIT 1")
    fun getParentSession(): Flow<ParentSession?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun loginParent(session: ParentSession)

    @Query("DELETE FROM parent_sessions")
    suspend fun logoutParent()
}
