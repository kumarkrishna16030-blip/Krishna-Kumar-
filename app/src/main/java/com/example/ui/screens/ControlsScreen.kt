package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRestriction
import com.example.ui.MainViewModel

@Composable
fun ControlsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val child by viewModel.childProfile.collectAsState()
    val appRestrictions by viewModel.appRestrictions.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Instant Lockdown Center
        item {
            val instantLocked = child?.statusText == "DEVICE INSTANT LOCKED"
            
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (instantLocked) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (instantLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (instantLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = "Lock State",
                                    tint = if (instantLocked) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            
                            Column {
                                Text(
                                    text = "Family Master Lock",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (instantLocked) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (instantLocked) {
                                        "Leonardo's phone is fully blocked."
                                    } else {
                                        "Standard boundaries active."
                                    },
                                    fontSize = 12.sp,
                                    color = if (instantLocked) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = instantLocked,
                            onCheckedChange = { viewModel.toggleInstantDeviceLock(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.error,
                                checkedTrackColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            modifier = Modifier.testTag("master_lock_switch")
                        )
                    }
                }
            }
        }

        // Screen Time Slider Center
        item {
            child?.let { info ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = "Limit Icon",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Adjust Max Daily Limit",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val currentLimit = info.maxScreenTimeAllowedMinutes
                        Text(
                            text = "Daily Screen Hours Allowed: ${currentLimit / 60}h ${currentLimit % 60}m ($currentLimit mins)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Slider(
                            value = currentLimit.toFloat(),
                            onValueChange = { viewModel.updateScreenTimeLimit(it.toInt()) },
                            valueRange = 30f..360f,
                            steps = 21, // 30, 45, 60, ... and so on
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("screen_time_slider")
                        )

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("30 mins", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("3 hrs", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("6 hrs (Max)", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }

        // Restricted Application List Title
        item {
            Text(
                text = "INDIVIDUAL APPLICATION POLICIES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        // Banned Apps Switch Lists
        items(appRestrictions, key = { it.packageName }) { app ->
            AppRestrictionRow(
                app = app,
                onBlockToggle = { shouldBlock ->
                    viewModel.toggleAppBlock(app.packageName, shouldBlock)
                },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
fun AppRestrictionRow(
    app: AppRestriction,
    onBlockToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryIcon = remember(app.category) {
        when (app.category) {
            "Social Media" -> Icons.Default.Groups
            "Entertainment" -> Icons.Default.PlayCircleOutline
            "Games" -> Icons.Default.VideogameAsset
            "Browsers" -> Icons.Default.Language
            else -> Icons.Default.Apps
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (app.isBlocked) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Category icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (app.isBlocked) {
                                MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (app.isBlocked) Icons.Default.Block else categoryIcon,
                        contentDescription = app.category,
                        tint = if (app.isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = app.appName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (app.isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${app.category} • Today's Usage: ${app.usageMinutesToday}m / limit: ${app.limitMinutesPerDay}m",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Switch(
                checked = app.isBlocked,
                onCheckedChange = onBlockToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.error,
                    checkedTrackColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.testTag("block_switch_${app.appName.lowercase()}")
            )
        }
    }
}
