package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                // Main reactive layout
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isTablet = maxWidth >= 600.dp
                    
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        FamiliaApp(
                            viewModel = viewModel,
                            isTablet = isTablet
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeApi::class)
@Composable
fun FamiliaApp(
    viewModel: MainViewModel,
    isTablet: Boolean
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val toastMsg by viewModel.toastMessage.collectAsState()
    val flags by viewModel.flaggedActivities.collectAsState()
    val geofences by viewModel.geofences.collectAsState()
    val context = LocalContext.current

    // Observe toast/status events and display standard native toast messages safely
    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    if (currentScreen is Screen.Login) {
        LoginScreen(viewModel = viewModel)
    } else {
        // Logged in console container
        Scaffold(
            bottomBar = {
                if (!isTablet) {
                    FamiliaBottomBar(
                        currentScreen = currentScreen,
                        alertsCount = flags.size,
                        locationBreached = geofences.any { it.isViolated },
                        onNavigate = { viewModel.navigateTo(it) }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Show side navigation rail if on a wider tablet format
                if (isTablet) {
                    FamiliaNavRail(
                        currentScreen = currentScreen,
                        alertsCount = flags.size,
                        locationBreached = geofences.any { it.isViolated },
                        onNavigate = { viewModel.navigateTo(it) }
                    )
                }

                // Dynamic animatable display workspace
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                        },
                        label = "screen_transition"
                    ) { target ->
                        when (target) {
                            Screen.Dashboard -> DashboardScreen(viewModel = viewModel)
                            Screen.Logs -> ActivityLogScreen(viewModel = viewModel)
                            Screen.Alerts -> AlertsScreen(viewModel = viewModel)
                            Screen.Controls -> ControlsScreen(viewModel = viewModel)
                            Screen.Location -> LocationScreen(viewModel = viewModel)
                            else -> DashboardScreen(viewModel = viewModel)
                        }
                    }

                    // Floating overlays for geofence entry/departure notifications
                    GeofenceNotificationOverlay(
                        viewModel = viewModel,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(99f)
                    )
                    
                    GeofenceNotificationModal(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun FamiliaBottomBar(
    currentScreen: Screen,
    alertsCount: Int,
    locationBreached: Boolean,
    onNavigate: (Screen) -> Unit
) {
    NavigationBar(
        modifier = Modifier.testTag("familia_bottom_navigation"),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        val items = listOf(
            NavigationItem(Screen.Dashboard, Icons.Default.Dashboard, "Monitor"),
            NavigationItem(Screen.Logs, Icons.Default.List, "Logs"),
            NavigationItem(Screen.Alerts, Icons.Default.Notifications, "Alerts", alertsCount),
            NavigationItem(Screen.Controls, Icons.Default.Security, "Boundaries"),
            NavigationItem(Screen.Location, Icons.Default.MyLocation, "Location", isSpecialAlert = locationBreached)
        )

        items.forEach { item ->
            val isSelected = currentScreen::class == item.screen::class
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    BadgedIcon(item = item)
                },
                label = { Text(item.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_btn_${item.label.lowercase()}")
            )
        }
    }
}

@Composable
fun FamiliaNavRail(
    currentScreen: Screen,
    alertsCount: Int,
    locationBreached: Boolean,
    onNavigate: (Screen) -> Unit
) {
    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .testTag("familia_navigation_rail"),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Brand Shield Icon
        Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = "Familia Brand",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        val items = listOf(
            NavigationItem(Screen.Dashboard, Icons.Default.Dashboard, "Monitor"),
            NavigationItem(Screen.Logs, Icons.Default.List, "Logs"),
            NavigationItem(Screen.Alerts, Icons.Default.Notifications, "Alerts", alertsCount),
            NavigationItem(Screen.Controls, Icons.Default.Security, "Boundaries"),
            NavigationItem(Screen.Location, Icons.Default.MyLocation, "Location", isSpecialAlert = locationBreached)
        )

        items.forEach { item ->
            val isSelected = currentScreen::class == item.screen::class
            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(item.screen) },
                icon = {
                    BadgedIcon(item = item)
                },
                label = { Text(item.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_rail_btn_${item.label.lowercase()}")
            )
        }
    }
}

@Composable
fun BadgedIcon(item: NavigationItem) {
    BadgedBox(
        badge = {
            if (item.badgeCount > 0) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("nav_badge_${item.label.lowercase()}")
                ) {
                    Text(
                        text = item.badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (item.isSpecialAlert) {
                // Pulsing notification dot
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                )
            }
        }
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            modifier = Modifier.size(24.dp)
        )
    }
}

data class NavigationItem(
    val screen: Screen,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val badgeCount: Int = 0,
    val isSpecialAlert: Boolean = false
)
