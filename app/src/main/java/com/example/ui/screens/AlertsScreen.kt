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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActivityLog
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlertsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val flaggedActivities by viewModel.flaggedActivities.collectAsState()
    val restrictions by viewModel.appRestrictions.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Red Guard Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (flaggedActivities.isNotEmpty()) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    }
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (flaggedActivities.isNotEmpty()) Color.White else MaterialTheme.colorScheme.primary
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (flaggedActivities.isNotEmpty()) Icons.Default.NewReleases else Icons.Default.VerifiedUser,
                            contentDescription = "Status Shield",
                            tint = if (flaggedActivities.isNotEmpty()) MaterialTheme.colorScheme.error else Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (flaggedActivities.isNotEmpty()) "CRITICAL ALERTS DETECTED" else "FAMILY NETWORK SAFE",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (flaggedActivities.isNotEmpty()) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (flaggedActivities.isNotEmpty()) {
                                "There are ${flaggedActivities.size} items matching safety boundaries warnings."
                            } else {
                                "All filters are clean. No boundaries breached today."
                            },
                            fontSize = 12.sp,
                            color = if (flaggedActivities.isNotEmpty()) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        if (flaggedActivities.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Safe",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Leonardo is safe!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "No inappropriate searches, banned app violations, or geofence boundary anomalies logged.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(flaggedActivities, key = { it.id }) { alert ->
                AlertItemCard(
                    alert = alert,
                    isTikTokBlocked = restrictions.find { it.packageName == "com.zhiliaoapp.musically" }?.isBlocked ?: false,
                    isRobloxBlocked = restrictions.find { it.packageName == "com.roblox.client" }?.isBlocked ?: false,
                    onBlockTikTok = { viewModel.toggleAppBlock("com.zhiliaoapp.musically", true) },
                    onBlockRoblox = { viewModel.toggleAppBlock("com.roblox.client", true) },
                    onDismiss = { viewModel.deleteActivityLog(alert.id) },
                    onResolveLocation = { viewModel.resolveGeofenceBreach() },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
fun AlertItemCard(
    alert: ActivityLog,
    isTikTokBlocked: Boolean,
    isRobloxBlocked: Boolean,
    onBlockTikTok: () -> Unit,
    onBlockRoblox: () -> Unit,
    onResolveLocation: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val timeStr = remember(alert.timestamp) { formatter.format(Date(alert.timestamp)) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = alert.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Text(
                    text = timeStr,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = alert.details,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Rule,
                            contentDescription = "Rule Violated",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "VIOLATION: ${alert.flagReason.uppercase()}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Pills / Remedies options
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Determine custom dynamic button remedies!
                val detailStringLC = alert.details.lowercase()
                val titleStringLC = alert.title.lowercase()
                
                when {
                    detailStringLC.contains("tiktok") -> {
                        if (!isTikTokBlocked) {
                            Button(
                                onClick = onBlockTikTok,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("action_remedy_block_tiktok")
                            ) {
                                Text("Add Locked Block", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Text("TikTok Safely Blocked", fontSize = 11.sp)
                            }
                        }
                    }
                    detailStringLC.contains("roblox") -> {
                        if (!isRobloxBlocked) {
                            Button(
                                onClick = onBlockRoblox,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("action_remedy_block_roblox")
                            ) {
                                Text("Block Roblox", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Text("Roblox Blocked", fontSize = 11.sp)
                            }
                        }
                    }
                    titleStringLC.contains("skatepark") || titleStringLC.contains("boundary") || detailStringLC.contains("skatepark") || detailStringLC.contains("boundary") -> {
                        Button(
                            onClick = onResolveLocation,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("action_remedy_resolve_location")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Resolve",
                                modifier = Modifier.size(14.dp).padding(end = 2.dp)
                            )
                            Text("Clear Breach", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        // Standard warning bypass - open screen limits
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("action_remedy_dismiss_standard")
                        ) {
                            Text("Acknowledge & Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Delete/dismiss cross-alert button
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("dismiss_alert_card_button")
                ) {
                    Text("Dismiss", fontSize = 11.sp)
                }
            }
        }
    }
}
