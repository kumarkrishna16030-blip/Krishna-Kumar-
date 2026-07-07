package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLog
import com.example.data.ActivityRepository
import com.example.data.AppDatabase
import com.example.data.AppRestriction
import com.example.data.ChildProfile
import com.example.data.Geofence
import com.example.data.ParentSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface Screen {
    object Login : Screen
    object Dashboard : Screen
    object Logs : Screen
    object Alerts : Screen
    object Controls : Screen
    object Location : Screen
}

enum class LogFilter {
    ALL, APP_USAGE, WEB_SURF, SEARCH, ALERTS
}

data class CatScreentime(
    val category: String,
    val minutes: Int,
    val colorHex: String
)

data class DayScreentime(
    val dayName: String,
    val dateLabel: String,
    val categories: List<CatScreentime>
)

data class GeofenceAlertEvent(
    val geofenceId: Int,
    val geofenceName: String,
    val isSafeZone: Boolean,
    val isEntry: Boolean, // true if entered, false if left
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _currentGeofenceAlert = MutableStateFlow<GeofenceAlertEvent?>(null)
    val currentGeofenceAlert: StateFlow<GeofenceAlertEvent?> = _currentGeofenceAlert.asStateFlow()

    private var previousStatesInitialized = false
    private val previousGeofenceStates = mutableMapOf<Int, Boolean>()

    fun dismissGeofenceAlert() {
        _currentGeofenceAlert.value = null
    }

    private val repository: ActivityRepository
    val authManager = com.example.data.FirebaseAuthManager(application)

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _childLat = MutableStateFlow(37.7749) // Default: Safe Home lat
    val childLat: StateFlow<Double> = _childLat.asStateFlow()

    private val _childLon = MutableStateFlow(-122.4194) // Default: Safe Home lon
    val childLon: StateFlow<Double> = _childLon.asStateFlow()

    private val _selectedChildId = MutableStateFlow(1)
    val selectedChildId: StateFlow<Int> = _selectedChildId.asStateFlow()

    val childProfile: StateFlow<ChildProfile?>
    val childProfiles: StateFlow<List<ChildProfile>>
    val allActivities: StateFlow<List<ActivityLog>>
    val flaggedActivities: StateFlow<List<ActivityLog>>
    val appRestrictions: StateFlow<List<AppRestriction>>
    val geofences: StateFlow<List<Geofence>>
    val parentSession: StateFlow<ParentSession?>

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Login)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _logFilter = MutableStateFlow(LogFilter.ALL)
    val logFilter: StateFlow<LogFilter> = _logFilter.asStateFlow()

    // Status message for interactive feedback
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _screentimeHistory = MutableStateFlow<List<DayScreentime>>(
        listOf(
            DayScreentime(
                dayName = "Tue",
                dateLabel = "06/02",
                categories = listOf(
                    CatScreentime("Games", 30, "#FF7043"),
                    CatScreentime("Social Media", 45, "#5C6BC0"),
                    CatScreentime("Entertainment", 35, "#26C6DA"),
                    CatScreentime("Education", 50, "#66BB6A")
                )
            ),
            DayScreentime(
                dayName = "Wed",
                dateLabel = "06/03",
                categories = listOf(
                    CatScreentime("Games", 25, "#FF7043"),
                    CatScreentime("Social Media", 50, "#5C6BC0"),
                    CatScreentime("Entertainment", 40, "#26C6DA"),
                    CatScreentime("Education", 60, "#66BB6A")
                )
            ),
            DayScreentime(
                dayName = "Thu",
                dateLabel = "06/04",
                categories = listOf(
                    CatScreentime("Games", 40, "#FF7043"),
                    CatScreentime("Social Media", 55, "#5C6BC0"),
                    CatScreentime("Entertainment", 30, "#26C6DA"),
                    CatScreentime("Education", 45, "#66BB6A")
                )
            ),
            DayScreentime(
                dayName = "Fri",
                dateLabel = "06/05",
                categories = listOf(
                    CatScreentime("Games", 64, "#FF7043"),
                    CatScreentime("Social Media", 80, "#5C6BC0"),
                    CatScreentime("Entertainment", 70, "#26C6DA"),
                    CatScreentime("Education", 32, "#66BB6A")
                )
            ),
            DayScreentime(
                dayName = "Sat",
                dateLabel = "06/06",
                categories = listOf(
                    CatScreentime("Games", 95, "#FF7043"),
                    CatScreentime("Social Media", 110, "#5C6BC0"),
                    CatScreentime("Entertainment", 85, "#26C6DA"),
                    CatScreentime("Education", 18, "#66BB6A")
                )
            ),
            DayScreentime(
                dayName = "Sun",
                dateLabel = "06/07",
                categories = listOf(
                    CatScreentime("Games", 82, "#FF7043"),
                    CatScreentime("Social Media", 75, "#5C6BC0"),
                    CatScreentime("Entertainment", 60, "#26C6DA"),
                    CatScreentime("Education", 22, "#66BB6A")
                )
            ),
            DayScreentime(
                dayName = "Mon",
                dateLabel = "06/08",
                categories = listOf(
                    CatScreentime("Games", 45, "#FF7043"),
                    CatScreentime("Social Media", 60, "#5C6BC0"),
                    CatScreentime("Entertainment", 50, "#26C6DA"),
                    CatScreentime("Education", 40, "#66BB6A")
                )
            )
        )
    )
    val screentimeHistory: StateFlow<List<DayScreentime>> = _screentimeHistory.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ActivityRepository(database.activityDao())

        // Set up reactive streams
        childProfiles = repository.childProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        @OptIn(ExperimentalCoroutinesApi::class)
        childProfile = _selectedChildId
            .flatMapLatest { id -> repository.getChildProfileFlow(id) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = null
            )

        allActivities = repository.allActivities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        flaggedActivities = repository.flaggedActivities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        appRestrictions = repository.appRestrictions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        geofences = repository.geofences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList()
        )

        parentSession = repository.parentSession.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

        // Initialize and pre-populate if needed
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
            // Check if there is already an active login session in local DB or via Firebase
            val session = repository.parentSession.first()
            val hasSession = (session != null && session.isLoggedIn) || authManager.isUserLoggedIn()
            if (hasSession) {
                // Keep Local Room session synced
                if (session == null && authManager.isUserLoggedIn()) {
                    authManager.getCurrentUserEmail()?.let { repository.login(it) }
                }
                _currentScreen.value = Screen.Dashboard
            } else {
                _currentScreen.value = Screen.Login
            }
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun setLogFilter(filter: LogFilter) {
        _logFilter.value = filter
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun loginParent(email: String, password: String) {
        viewModelScope.launch {
            if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _toastMessage.value = "Please enter a valid family administrator email."
                return@launch
            }
            if (password.length < 6) {
                _toastMessage.value = "Password must be at least 6 characters."
                return@launch
            }

            _authLoading.value = true
            authManager.login(email, password) { success, message ->
                viewModelScope.launch {
                    _authLoading.value = false
                    if (success) {
                        repository.login(email)
                        _currentScreen.value = Screen.Dashboard
                        _toastMessage.value = message ?: "Successfully authenticated family workspace."
                    } else {
                        _toastMessage.value = message ?: "Authentication failed."
                    }
                }
            }
        }
    }

    fun registerParent(email: String, password: String) {
        viewModelScope.launch {
            if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _toastMessage.value = "Please enter a valid family administrator email."
                return@launch
            }
            if (password.length < 6) {
                _toastMessage.value = "Password must be at least 6 characters."
                return@launch
            }

            _authLoading.value = true
            authManager.register(email, password) { success, message ->
                viewModelScope.launch {
                    _authLoading.value = false
                    if (success) {
                        repository.login(email)
                        _currentScreen.value = Screen.Dashboard
                        _toastMessage.value = message ?: "Administrator registered successfully!"
                        
                        // Seed an activity log for account creation event
                        repository.addActivity(
                            ActivityLog(
                                type = "ALERT",
                                title = "New Admin Registered",
                                details = "Secure parent account setup complete using Firebase Auth standard controls.",
                                isFlagged = false
                            )
                        )
                    } else {
                        _toastMessage.value = message ?: "Registration failed."
                    }
                }
            }
        }
    }

    fun logoutParent() {
        viewModelScope.launch {
            authManager.logout()
            repository.logout()
            _currentScreen.value = Screen.Login
            _toastMessage.value = "Logged out from controller workspace."
        }
    }

    fun toggleAppBlock(packageName: String, shouldBlock: Boolean) {
        viewModelScope.launch {
            repository.setAppBlocked(packageName, shouldBlock)
            val app = appRestrictions.value.find { it.packageName == packageName }
            if (app != null) {
                _toastMessage.value = if (shouldBlock) {
                    "${app.appName} is now strictly BLOCKED on Leonardo's device."
                } else {
                    "Permissions restored for ${app.appName}."
                }

                // If blocking/unblocking, let's insert a parent-forced activity event
                repository.addActivity(
                    ActivityLog(
                        type = "ALERT",
                        title = if (shouldBlock) "App Block Applied" else "App Lock Released",
                        details = "Parent console forced restriction status on ${app.appName}.",
                        isFlagged = shouldBlock,
                        flagReason = if (shouldBlock) "Blocked by family administrator" else ""
                    )
                )
            }
        }
    }

    fun updateScreenTimeLimit(minutes: Int) {
        viewModelScope.launch {
            val current = childProfile.value ?: return@launch
            val updated = current.copy(maxScreenTimeAllowedMinutes = minutes)
            repository.updateChildProfile(updated)
            _toastMessage.value = "Daily screen time limit adjusted to $minutes minutes."
        }
    }

    fun toggleInstantDeviceLock(shouldLock: Boolean) {
        viewModelScope.launch {
            val current = childProfile.value ?: return@launch
            val updated = current.copy(
                statusText = if (shouldLock) "DEVICE INSTANT LOCKED" else "Studying",
                maxScreenTimeAllowedMinutes = if (shouldLock) 0 else 180
            )
            repository.updateChildProfile(updated)
            _toastMessage.value = if (shouldLock) {
                "CHILD DEVICE SECURELY RE-LOCKED POSITIVELY"
            } else {
                "Child device controls set back. Virtual sandbox active."
            }

            // Log event
            repository.addActivity(
                ActivityLog(
                    type = "ALERT",
                    title = if (shouldLock) "Instant Lock Activated" else "Remote Unlock Received",
                    details = "Master lock command triggered remotely by parent family administrator.",
                    isFlagged = shouldLock,
                    flagReason = if (shouldLock) "Instant lock override" else ""
                )
            )
        }
    }

    fun deleteActivityLog(id: Int) {
        viewModelScope.launch {
            repository.deleteActivity(id)
            _toastMessage.value = "History log cleared and dismissed."
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearActivities()
            _toastMessage.value = "Activity dashboard purged completely."
        }
    }

    fun refreshBatterySim() {
        viewModelScope.launch {
            val current = childProfile.value ?: return@launch
            val nextBattery = Random.nextInt(20, 100)
            val updatedStatus = when {
                nextBattery < 30 -> "Battery extremely low! Send charging alert"
                Random.nextBoolean() -> "Playing (Indoor sandbox)"
                else -> "Active study session"
            }
            val updated = current.copy(
                batteryPercent = nextBattery,
                statusText = updatedStatus,
                isOnline = true
            )
            repository.updateChildProfile(updated)
            _toastMessage.value = "Simulating remote ping to S23 FE. Battery state: $nextBattery%"
        }
    }

    // SIMULATORS (For Parent Interaction & Testing)
    private val randomApps = listOf(
        Pair("com.roblox.client", "Roblox"),
        Pair("com.zhiliaoapp.musically", "TikTok"),
        Pair("com.google.android.youtube", "YouTube"),
        Pair("com.facebook.katana", "Facebook"),
        Pair("com.mojang.minecraftpe", "Minecraft"),
        Pair("org.wikipedia", "Wikipedia"),
        Pair("com.duolingo", "Duolingo")
    )

    private val safeWebsites = listOf(
        "nationalgeographic.com/animals",
        "khanacademy.org/math",
        "scratch.mit.edu/studios",
        "codingforkids.org",
        "nasa.gov/kids-club"
    )

    private val suspiciousWebsites = listOf(
        "proxy-vpn-cheat-unblocked.net",
        "anonymous-chat-online.cx",
        "cheap-vape-retailers.org",
        "bypass-school-security.cc"
    )

    private val safeSearches = listOf(
        "how does solar eclipse happen?",
        "best kid-friendly coding programs",
        "how to draw a realistic red panda",
        "minecraft redstone clock tutorial"
    )

    private val warningSearches = listOf(
        "how to forge parent signatures neatly",
        "where to buy tobacco without ID near school",
        "how to factory reset samsung phone without owner account",
        "can teachers see what you search on incognito wifi"
    )

    fun simulateNormalActivity() {
        viewModelScope.launch {
            val randomVal = Random.nextInt(3)
            val log = when (randomVal) {
                0 -> {
                    val app = randomApps.random()
                    // Check if app is blocked
                    val restriction = appRestrictions.value.find { it.packageName == app.first }
                    val isBlocked = restriction?.isBlocked ?: false
                    
                    if (isBlocked) {
                        ActivityLog(
                            type = "ALERT",
                            title = "Blocked App Access Blocked",
                            details = "Leonardo attempted to open ${app.second}, but familial lock prevented access.",
                            isFlagged = true,
                            flagReason = "Active parent restriction policy"
                        )
                    } else {
                        // Increase screen time info too!
                        val profile = childProfile.value
                        if (profile != null) {
                            repository.updateChildProfile(
                                profile.copy(totalScreenTimeMinutesToday = profile.totalScreenTimeMinutesToday + 10)
                            )
                        }
                        ActivityLog(
                            type = "APP_USAGE",
                            title = "${app.second} Opened",
                            details = "Used app for approximately 10 minutes in split-screen workspace mode.",
                            isFlagged = false
                        )
                    }
                }
                1 -> {
                    val url = safeWebsites.random()
                    ActivityLog(
                        type = "WEB_SURF",
                        title = "Visits Safe Web",
                        details = "Visited: $url using secured kid filter.",
                        isFlagged = false
                    )
                }
                else -> {
                    val q = safeSearches.random()
                    ActivityLog(
                        type = "SEARCH",
                        title = "Safe Search Conducted",
                        details = "Search: '$q'",
                        isFlagged = false
                    )
                }
            }
            repository.addActivity(log)
            _toastMessage.value = "New positive action recorded for child."
        }
    }

    fun simulateSuspiciousActivity() {
        viewModelScope.launch {
            val randomVal = Random.nextInt(3)
            val log = when (randomVal) {
                0 -> {
                    // Visited forbidden site
                    val url = suspiciousWebsites.random()
                    ActivityLog(
                        type = "WEB_SURF",
                        title = "Suspicious Connection Blocked",
                        details = "Attempted to visit restricted location: $url. WebFilter category matching: Evasion & Adult.",
                        isFlagged = true,
                        flagReason = "Restricted domain connection"
                    )
                }
                1 -> {
                    // Sent flagged search
                    val q = warningSearches.random()
                    ActivityLog(
                        type = "SEARCH",
                        title = "Inappropriate Search Query Flagged",
                        details = "Searched: '$q'. Parent notified automatically.",
                        isFlagged = true,
                        flagReason = "Content Violation Keyword Warning"
                    )
                }
                else -> {
                    // Enter forbidden geofence
                    val profile = childProfile.value
                    if (profile != null) {
                        repository.updateChildProfile(profile.copy(statusText = "Geofence Breach Event!"))
                    }
                    // Toggle a geofence violation status
                    repository.updateGeofenceViolation(3, true)
                    
                    ActivityLog(
                        type = "ALERT",
                        title = "Danger Boundary Alert",
                        details = "Leonardo breached 'Central Skatepark (Restricted area)' border limits at 5:00 PM.",
                        isFlagged = true,
                        flagReason = "Unsafe Location Entry"
                    )
                }
            }
            repository.addActivity(log)
            _toastMessage.value = "CRITICAL PARENT NOTIFICATION: suspicious child action logged!"
        }
    }

    fun resolveGeofenceBreach(id: Int = 3) {
        viewModelScope.launch {
            repository.updateGeofenceViolation(id, false)
            val current = childProfile.value ?: return@launch
            repository.updateChildProfile(current.copy(statusText = "Studying"))
            _toastMessage.value = "Location safety status reset. Safe environment confirmed."
        }
    }

    fun updateSimulatedChildLocation(lat: Double, lon: Double) {
        viewModelScope.launch {
            _childLat.value = lat
            _childLon.value = lon
            
            val currentGeofences = geofences.value
            var breachDetected = false
            var breachedGeofenceName = ""

            for (gf in currentGeofences) {
                val latDelta = (lat - gf.latitude) * 111139.0
                val lonDelta = (lon - gf.longitude) * 111139.0 * Math.cos(Math.toRadians(lat))
                val distance = Math.sqrt(latDelta * latDelta + lonDelta * lonDelta)

                val isInside = distance <= gf.radiusMeters
                
                // Track transition
                if (previousStatesInitialized) {
                    val previouslyInside = previousGeofenceStates[gf.id]
                    if (previouslyInside != null && previouslyInside != isInside) {
                        _currentGeofenceAlert.value = GeofenceAlertEvent(
                            geofenceId = gf.id,
                            geofenceName = gf.name,
                            isSafeZone = gf.isSafeZone,
                            isEntry = isInside
                        )
                        
                        val actionText = if (isInside) "entered" else "left"
                        val zoneLabel = if (gf.isSafeZone) "designated Safe Haven" else "restricted"
                        val detailsText = "Leonardo $actionText $zoneLabel zone: '${gf.name}'."
                        repository.addActivity(
                            ActivityLog(
                                type = "ALERT",
                                title = if (isInside) "Zone Entry Alarm" else "Zone Departure Alarm",
                                details = detailsText,
                                isFlagged = if (gf.isSafeZone) !isInside else isInside,
                                flagReason = if (gf.isSafeZone) "Safe Zone Departure" else "Restrained Zone Intrusion"
                            )
                        )
                    }
                }
                previousGeofenceStates[gf.id] = isInside
                
                if (gf.isSafeZone) {
                    if (!isInside) {
                        val inAnySafeZone = currentGeofences.filter { it.isSafeZone }.any {
                            val dLat = (lat - it.latitude) * 111139.0
                            val dLon = (lon - it.longitude) * 111139.0 * Math.cos(Math.toRadians(lat))
                            val dist = Math.sqrt(dLat * dLat + dLon * dLon)
                            dist <= it.radiusMeters
                        }
                        if (!inAnySafeZone) {
                            breachDetected = true
                            breachedGeofenceName = "Unprotected Neutral Zone"
                            if (!gf.isViolated) {
                                repository.updateGeofenceViolation(gf.id, true)
                                if (!previousStatesInitialized) {
                                    repository.addActivity(
                                        ActivityLog(
                                            type = "ALERT",
                                            title = "Safe Boundary Alarm",
                                            details = "Leonardo departed from designated Safe Haven area and is in unsupervised space.",
                                            isFlagged = true,
                                            flagReason = "Safe Zone Departure"
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        if (gf.isViolated) {
                            repository.updateGeofenceViolation(gf.id, false)
                        }
                    }
                } else {
                    if (isInside) {
                        breachDetected = true
                        breachedGeofenceName = gf.name
                        if (!gf.isViolated) {
                            repository.updateGeofenceViolation(gf.id, true)
                            if (!previousStatesInitialized) {
                                repository.addActivity(
                                    ActivityLog(
                                        type = "ALERT",
                                        title = "Dangerous Zone Entry",
                                        details = "Leonardo triggered security radar alert in restricted area '${gf.name}'.",
                                        isFlagged = true,
                                        flagReason = "Restrained Zone Intrusion"
                                    )
                                )
                            }
                        }
                    } else {
                        if (gf.isViolated) {
                            repository.updateGeofenceViolation(gf.id, false)
                        }
                    }
                }
            }

            previousStatesInitialized = true

            val currentProfile = childProfile.value
            if (currentProfile != null) {
                val newStatus = if (breachDetected) {
                     "Breached: $breachedGeofenceName"
                } else {
                    val insideGf = currentGeofences.find {
                        val dLat = (lat - it.latitude) * 111139.0
                        val dLon = (lon - it.longitude) * 111139.0 * Math.cos(Math.toRadians(lat))
                        val dist = Math.sqrt(dLat * dLat + dLon * dLon)
                        dist <= it.radiusMeters
                    }
                    insideGf?.let { "Located near ${it.name}" } ?: "In Transit (Safe)"
                }
                repository.updateChildProfile(currentProfile.copy(statusText = newStatus, isOnline = true))
            }

            if (breachDetected) {
                _toastMessage.value = "CRITICAL LIMIT: Child outside safe environment or inside '$breachedGeofenceName'!"
            } else {
                _toastMessage.value = "Live coordinates tracked at: ${String.format("%.4f", lat)}, ${String.format("%.4f", lon)}"
            }
        }
    }

    fun addNewGeofence(name: String, lat: Double, lon: Double, radiusMeters: Double, isSafeZone: Boolean) {
        viewModelScope.launch {
            if (name.isBlank()) {
                _toastMessage.value = "Please enter a valid geofence boundary name."
                return@launch
            }
            val newGf = Geofence(
                name = name,
                latitude = lat,
                longitude = lon,
                radiusMeters = radiusMeters,
                isSafeZone = isSafeZone,
                isViolated = false
            )
            repository.addGeofence(newGf)
            _toastMessage.value = "Geofence boundary '$name' created dynamically on family control map."
            
            repository.addActivity(
                ActivityLog(
                    type = "ALERT",
                    title = "New Map Guard Initiated",
                    details = "Parent added active boundary monitor rules for $name.",
                    isFlagged = false
                )
            )
        }
    }

    fun addCustomAppPivot(appName: String, packageName: String, category: String, limitMinutes: Int) {
        viewModelScope.launch {
            val restriction = AppRestriction(
                packageName = packageName,
                appName = appName,
                category = category,
                usageMinutesToday = 0,
                limitMinutesPerDay = limitMinutes,
                isBlocked = false
            )
            repository.addAppRestriction(restriction)
            _toastMessage.value = "Active restriction policy bound for '$appName' ($packageName)."
            
            repository.addActivity(
                ActivityLog(
                    type = "ALERT",
                    title = "Remote App Registered",
                    details = "Admin registered a new remote lock hook on '$appName' with daily limit of $limitMinutes mins.",
                    isFlagged = false
                )
            )
        }
    }

    fun simulateAppScreentime(category: String, minutes: Int) {
        val currentList = _screentimeHistory.value.toMutableList()
        if (currentList.isEmpty()) return
        
        // Find today ("Mon") which is the last item in the list
        val todayIndex = currentList.size - 1
        val today = currentList[todayIndex]
        val updatedCategories = today.categories.map {
            if (it.category.lowercase().contains(category.lowercase()) || category.lowercase().contains(it.category.lowercase())) {
                val newMins = (it.minutes + minutes).coerceAtLeast(0)
                it.copy(minutes = newMins)
            } else {
                it
            }
        }
        currentList[todayIndex] = today.copy(categories = updatedCategories)
        _screentimeHistory.value = currentList
        
        // Also update child profile's totalScreenTimeMinutesToday
        viewModelScope.launch {
            val totalToday = updatedCategories.sumOf { it.minutes }
            val currentP = childProfile.value ?: return@launch
            repository.updateChildProfile(currentP.copy(totalScreenTimeMinutesToday = totalToday))
            if (minutes > 0) {
                _toastMessage.value = "Registered: +$minutes minutes added to '$category' tracker."
            } else {
                _toastMessage.value = "Registered: ${minutes} minutes removed from '$category' tracker."
            }
        }
    }

    fun postToastMessage(message: String) {
        _toastMessage.value = message
    }

    fun selectChildProfile(id: Int) {
        _selectedChildId.value = id
        postToastMessage("Monitoring active device: ID $id")
    }
}
