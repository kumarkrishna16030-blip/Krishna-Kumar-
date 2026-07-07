package com.example.data

import kotlinx.coroutines.flow.Flow

class ActivityRepository(private val activityDao: ActivityDao) {

    val childProfile: Flow<ChildProfile?> = activityDao.getChildProfile(1)
    val childProfiles: Flow<List<ChildProfile>> = activityDao.getAllChildProfiles()
    val allActivities: Flow<List<ActivityLog>> = activityDao.getAllActivities()
    val flaggedActivities: Flow<List<ActivityLog>> = activityDao.getFlaggedActivities()
    val appRestrictions: Flow<List<AppRestriction>> = activityDao.getAppRestrictions()
    val geofences: Flow<List<Geofence>> = activityDao.getGeofences()
    val parentSession: Flow<ParentSession?> = activityDao.getParentSession()

    fun getChildProfileFlow(id: Int): Flow<ChildProfile?> = activityDao.getChildProfile(id)

    suspend fun getChildProfileDirect(): ChildProfile? = activityDao.getChildProfileDirect(1)
    
    suspend fun getChildProfileDirect(id: Int): ChildProfile? = activityDao.getChildProfileDirect(id)

    suspend fun updateChildProfile(profile: ChildProfile) {
        activityDao.insertChildProfile(profile)
    }

    suspend fun addActivity(log: ActivityLog) {
        activityDao.insertActivity(log)
    }

    suspend fun addActivities(logs: List<ActivityLog>) {
        activityDao.insertActivities(logs)
    }

    suspend fun deleteActivity(id: Int) {
        activityDao.deleteActivityById(id)
    }

    suspend fun clearActivities() {
        activityDao.clearAllActivities()
    }

    suspend fun setAppBlocked(packageName: String, blocked: Boolean) {
        activityDao.updateAppBlockedStatus(packageName, blocked)
    }

    suspend fun setAppLimitMinutes(packageName: String, limitMinutes: Int) {
        activityDao.updateAppLimitMinutes(packageName, limitMinutes)
    }

    suspend fun addAppRestriction(restriction: AppRestriction) {
        activityDao.insertAppRestriction(restriction)
    }

    suspend fun addGeofence(geofence: Geofence) {
        activityDao.insertGeofence(geofence)
    }

    suspend fun updateGeofenceViolation(id: Int, violated: Boolean) {
        activityDao.updateGeofenceViolation(id, violated)
    }

    suspend fun login(email: String) {
        activityDao.loginParent(ParentSession(email = email))
    }

    suspend fun logout() {
        activityDao.logoutParent()
    }

    // Seeding logic when database is empty
    suspend fun prepopulateIfEmpty() {
        // Prepopulate child profiles
        val profile = activityDao.getChildProfileDirect(1)
        if (profile == null) {
            val profile1 = ChildProfile(
                id = 1,
                name = "Leonardo",
                age = 11,
                deviceName = "Samsung S23 FE",
                batteryPercent = 78,
                isOnline = true,
                totalScreenTimeMinutesToday = 145,
                maxScreenTimeAllowedMinutes = 180,
                statusText = "Gaming (Past allowed hours)"
            )
            val profile2 = ChildProfile(
                id = 2,
                name = "Sofia",
                age = 8,
                deviceName = "iPad Mini",
                batteryPercent = 92,
                isOnline = true,
                totalScreenTimeMinutesToday = 42,
                maxScreenTimeAllowedMinutes = 90,
                statusText = "Studying (Duolingo)"
            )
            val profile3 = ChildProfile(
                id = 3,
                name = "Lucas",
                age = 15,
                deviceName = "OnePlus Nord",
                batteryPercent = 15,
                isOnline = false,
                totalScreenTimeMinutesToday = 195,
                maxScreenTimeAllowedMinutes = 240,
                statusText = "Offline (Critically low battery)"
            )
            val profile4 = ChildProfile(
                id = 4,
                name = "Emma",
                age = 13,
                deviceName = "iPhone 14",
                batteryPercent = 64,
                isOnline = true,
                totalScreenTimeMinutesToday = 110,
                maxScreenTimeAllowedMinutes = 150,
                statusText = "Socializing (TikTok)"
            )
            activityDao.insertChildProfile(profile1)
            activityDao.insertChildProfile(profile2)
            activityDao.insertChildProfile(profile3)
            activityDao.insertChildProfile(profile4)

            // Prepopulate some realistic app restrictions
            val restrictions = listOf(
                AppRestriction("com.zhiliaoapp.musically", "TikTok", "Social Media", 45, 30, true),
                AppRestriction("com.google.android.youtube", "YouTube", "Entertainment", 50, 60, false),
                AppRestriction("com.discord", "Discord", "Social Media", 15, 45, false),
                AppRestriction("com.roblox.client", "Roblox", "Games", 35, 60, true),
                AppRestriction("com.snapchat.android", "Snapchat", "Social Media", 0, 30, false),
                AppRestriction("org.mozilla.firefox", "Firefox", "Browsers", 5, 120, false)
            )
            activityDao.insertAppRestrictions(restrictions)

            // Prepopulate geofences
            val geofences = listOf(
                Geofence(id = 1, name = "Safe Home", latitude = 37.7749, longitude = -122.4194, radiusMeters = 150.0, isSafeZone = true, isViolated = false),
                Geofence(id = 2, name = "Lincoln Middle School", latitude = 37.7894, longitude = -122.4012, radiusMeters = 200.0, isSafeZone = true, isViolated = false),
                Geofence(id = 3, name = "Central Skatepark (Restricted area)", latitude = 37.7654, longitude = -122.4289, radiusMeters = 100.0, isSafeZone = false, isViolated = true)
            )
            activityDao.insertGeofences(geofences)

            // Prepopulate initial child activity logs (including some flagged ones)
            val logs = listOf(
                ActivityLog(
                    type = "ALERT",
                    title = "Restricted Area Violation",
                    details = "Leonardo entered Central Skatepark (Restricted area) without authorized family companion.",
                    isFlagged = true,
                    flagReason = "Safety boundary breach"
                ),
                ActivityLog(
                    type = "SEARCH",
                    title = "Suspicious Search Query",
                    details = "Searched on Firefox: 'how to bypass parent wifi blocks silently'",
                    isFlagged = true,
                    flagReason = "Evasion Attempt"
                ),
                ActivityLog(
                    type = "APP_USAGE",
                    title = "Roblox Opened Beyond Allowed Time",
                    details = "Roblox was launched. Currently blocked by parental limits (limit: 60m / usage: 35m, forced lock).",
                    isFlagged = true,
                    flagReason = "Time Block Bypassed / Lock Active"
                ),
                ActivityLog(
                    type = "WEB_SURF",
                    title = "Visits Unsafe Website",
                    details = "Visited: uncensored-chat-lobby.com (Blocked Category: Unfiltered Social)",
                    isFlagged = true,
                    flagReason = "Inappropriate Web Content"
                ),
                ActivityLog(
                    type = "APP_USAGE",
                    title = "YouTube Launched",
                    details = "Watched educational channels & gaming walkthroughs for 22 mins.",
                    isFlagged = false
                ),
                ActivityLog(
                    type = "SEARCH",
                    title = "Search Query",
                    details = "Searched: 'how to build a potato battery science fair'",
                    isFlagged = false
                ),
                ActivityLog(
                    type = "WEB_SURF",
                    title = "Visits Safe Website",
                    details = "Visited: wikipedia.org/wiki/Potato_battery",
                    isFlagged = false
                ),
                ActivityLog(
                    type = "APP_USAGE",
                    title = "Duolingo Opened",
                    details = "Completed French daily practice for 12 minutes.",
                    isFlagged = false
                )
            )
            activityDao.insertActivities(logs)
        }
    }
}
