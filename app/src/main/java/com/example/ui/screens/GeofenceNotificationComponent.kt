package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.GeofenceAlertEvent
import com.example.ui.MainViewModel
import com.example.ui.Screen

@Composable
fun GeofenceNotificationOverlay(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val activeAlert by viewModel.currentGeofenceAlert.collectAsState()

    AnimatedVisibility(
        visible = activeAlert != null,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        ) + fadeIn(),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(300)
        ) + fadeOut(),
        modifier = modifier
    ) {
        activeAlert?.let { alert ->
            GeofenceAlertBanner(
                alert = alert,
                onDismiss = { viewModel.dismissGeofenceAlert() },
                onNavigateToMap = {
                    viewModel.dismissGeofenceAlert()
                    viewModel.navigateTo(Screen.Location)
                }
            )
        }
    }
}

@Composable
fun GeofenceAlertBanner(
    alert: GeofenceAlertEvent,
    onDismiss: () -> Unit,
    onNavigateToMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine critical threat levels
    // Entering Safe Zone or leaving Restricted Zone is positive (green)
    // Leaving Safe Zone or entering Restricted Zone is critical/severe (red/amber)
    val isPositive = (alert.isSafeZone && alert.isEntry) || (!alert.isSafeZone && !alert.isEntry)
    
    val cardBg = if (isPositive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }

    val textColor = if (isPositive) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    val iconThemeColor = if (isPositive) {
        Color(0xFF2E7D32)
    } else {
        MaterialTheme.colorScheme.error
    }

    val iconVector = if (isPositive) {
        if (alert.isEntry) Icons.Default.CheckCircle else Icons.Default.GpsFixed
    } else {
        if (alert.isEntry) Icons.Default.Dangerous else Icons.Default.Warning
    }

    val titleText = if (isPositive) {
        if (alert.isEntry) "CHILD SECURED" else "RESTRICTED AREA EXIT"
    } else {
        if (alert.isEntry) "GEOFENCE INTRUSION ALERT" else "SAFE BOUNDARY BREACH"
    }

    val statusDetails = if (alert.isSafeZone) {
        if (alert.isEntry) {
            "Leonardo entered designated Safe Haven: '${alert.geofenceName}'."
        } else {
            "Leonardo left designated Safe Haven area: '${alert.geofenceName}'!"
        }
    } else {
        if (alert.isEntry) {
            "Leonardo entered restricted zone: '${alert.geofenceName}'!"
        } else {
            "Leonardo departed from restricted area: '${alert.geofenceName}'."
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .statusBarsPadding()
            .testTag("geofence_notification_toast")
            .clickable { onNavigateToMap() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = "Alert Icon",
                            tint = iconThemeColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = titleText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = textColor,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Real-time Guardian Monitor",
                            fontSize = 10.sp,
                            color = textColor.copy(alpha = 0.7f)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f))
                        .testTag("dismiss_geofence_alert_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss Notification",
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = statusDetails,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("ack_geofence_alert_btn")
                ) {
                    Text(
                        text = "Acknowledge",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onNavigateToMap,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPositive) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("locate_geofence_alert_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Locate",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Inspect Map",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun GeofenceNotificationModal(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val activeAlert by viewModel.currentGeofenceAlert.collectAsState()
    
    activeAlert?.let { alert ->
        // We only show the modal mode for high critical boundary violations
        // E.g., Entering a restricted area, or leaving a safe zone.
        val isCritical = (alert.isSafeZone && !alert.isEntry) || (!alert.isSafeZone && alert.isEntry)
        
        if (isCritical) {
            Dialog(
                onDismissRequest = { viewModel.dismissGeofenceAlert() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Card(
                    modifier = modifier
                        .fillMaxWidth(0.9f)
                        .wrapContentHeight()
                        .testTag("geofence_notification_modal")
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.error,
                            shape = RoundedCornerShape(28.dp)
                        ),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Critical flashing badge header
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SecurityUpdateWarning,
                                contentDescription = "Critical Warning",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (alert.isSafeZone) "SECURED BOUNDARY DEPARTURE!" else "RESTRICTED AREA BREACH DETECTED!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "A live boundary event has been logged for Leonardo.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Message details panel
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f))
                                .padding(16.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (alert.isSafeZone) Icons.Default.NaturePeople else Icons.Default.Place,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = alert.geofenceName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Text(
                                    text = if (alert.isSafeZone) {
                                        "Leonardo departed from Designated Safe Haven area. Unsupervised transit detected."
                                    } else {
                                        "Leonardo entered Restricted Zone '${alert.geofenceName}'. Direct geofence violation."
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.dismissGeofenceAlert() },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("dismiss_modal_alert_btn")
                            ) {
                                Text("Acknowledge", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    viewModel.dismissGeofenceAlert()
                                    viewModel.navigateTo(Screen.Location)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("inspect_modal_alert_btn")
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Inspect Map", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
