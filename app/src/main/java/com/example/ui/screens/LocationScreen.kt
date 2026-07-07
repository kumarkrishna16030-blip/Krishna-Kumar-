package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Geofence
import com.example.ui.MainViewModel

// Continuously projects continuous Latitude/Longitude into 2D Canvas viewport coordinate offsets
fun getMapOffset(lat: Double, lon: Double, width: Float, height: Float): Offset {
    val minLat = 37.7600
    val maxLat = 37.7950
    val minLon = -122.4350
    val maxLon = -122.4000

    val yPct = 1.0f - ((lat - minLat) / (maxLat - minLat)).toFloat()
    val y = (yPct.coerceIn(0f, 1f) * 0.75f + 0.125f) * height

    val xPct = ((lon - minLon) / (maxLon - minLon)).toFloat()
    val x = (xPct.coerceIn(0f, 1f) * 0.75f + 0.125f) * width

    return Offset(x, y)
}

@Composable
fun LocationScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val geofences by viewModel.geofences.collectAsState()
    val child by viewModel.childProfile.collectAsState()
    val childLat by viewModel.childLat.collectAsState()
    val childLon by viewModel.childLon.collectAsState()

    val isBreached = geofences.any { it.isViolated }

    // Creator State for new Geofence Alerts
    var isCreatorExpanded by remember { mutableStateOf(false) }
    var newGfName by remember { mutableStateOf("") }
    var newGfIsSafe by remember { mutableStateOf(true) }
    var newGfRadius by remember { mutableStateOf(150.0) }
    var newGfLat by remember { mutableStateOf(37.7710) }
    var newGfLon by remember { mutableStateOf(-122.4150) }

    // Pulsing circle animation for map dots
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseSizeMultiplier by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radius"
    )
    val pulseAlphaMultiplier by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High fidelity map radar canvas
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Custom Canvas Drawing representing GPS locator radar
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .testTag("radar_map_canvas")
                    ) {
                        val w = size.width
                        val h = size.height
                        val center = Offset(w / 2f, h / 2f)

                        // 1. Draw coordinate grids
                        val gridPattern = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(0f, h / 2f),
                            end = Offset(w, h / 2f),
                            pathEffect = gridPattern,
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(w / 2f, 0f),
                            end = Offset(w / 2f, h),
                            pathEffect = gridPattern,
                            strokeWidth = 2f
                        )

                        // 2. Grid circles (Radar waves)
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = w / 4f,
                            center = center,
                            style = Stroke(width = 2f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.04f),
                            radius = w * 0.42f,
                            center = center,
                            style = Stroke(width = 2f)
                        )

                        // 3. Draw simulated streets representing neighborhood mapping
                        val streetColor = Color(0xFF334155) // Slate-700
                        // Diagonal main street
                        drawLine(color = streetColor, start = Offset(0f, 0f), end = Offset(w, h), strokeWidth = 8f)
                        // Horizontal cross street
                        drawLine(color = streetColor, start = Offset(0f, h * 0.35f), end = Offset(w, h * 0.35f), strokeWidth = 10f)
                        // Vertical school lane
                        drawLine(color = streetColor, start = Offset(w * 0.75f, 0f), end = Offset(w * 0.75f, h), strokeWidth = 8f)

                        // 4. Draw Geofence safe and unsafe boundaries dynamically
                        geofences.forEach { gf ->
                            val gfOffset = getMapOffset(gf.latitude, gf.longitude, w, h)
                            // Scale radius visually: 150m radius corresponds to about 35dp
                            val radiusPx = (gf.radiusMeters * 0.25).coerceIn(15.0, 90.0).dp.toPx()

                            val gfColor = if (gf.isViolated) {
                                Color(0xFFEF5350) // Red Alert
                            } else if (gf.isSafeZone) {
                                Color(0xFF4CAF50) // Green Safe Haven
                            } else {
                                Color(0xFFFF9800) // Orange Restricted
                            }

                            // Fill
                            drawCircle(
                                color = gfColor.copy(alpha = 0.12f),
                                radius = radiusPx,
                                center = gfOffset
                            )

                            // Border
                            drawCircle(
                                color = gfColor.copy(alpha = 0.45f),
                                radius = radiusPx,
                                center = gfOffset,
                                style = Stroke(width = 2.dp.toPx(), pathEffect = gridPattern)
                            )
                        }

                        // 5. Draw Parent base reference point (Blue core)
                        val parentHomeOffset = getMapOffset(37.7749, -122.4194, w, h)
                        drawCircle(
                            color = Color(0xFF2196F3),
                            radius = 6.dp.toPx(),
                            center = parentHomeOffset
                        )

                        // 6. Draw Child locator point dynamically projected
                        val childLocation = getMapOffset(childLat, childLon, w, h)
                        val locatorColor = if (isBreached) Color(0xFFEF5350) else Color(0xFF4CAF50)

                        // Pulsing outer halo
                        drawCircle(
                            color = locatorColor.copy(alpha = pulseAlphaMultiplier),
                            radius = 16.dp.toPx() * pulseSizeMultiplier,
                            center = childLocation
                        )

                        // Core anchor
                        drawCircle(
                            color = Color.White,
                            radius = 9.dp.toPx(),
                            center = childLocation
                        )
                        drawCircle(
                            color = locatorColor,
                            radius = 6.dp.toPx(),
                            center = childLocation
                        )
                    }

                    // Floating GPS labels overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Live Tracking: ${child?.deviceName ?: "S23 FE"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "GPS: ${String.format("%.4f", childLat)}° N, ${String.format("%.4f", childLon)}° W",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    // Pulsing red vs green zone status label
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isBreached) Color(0xFFEF5350) else Color(0xFF4CAF50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isBreached) "GEOFENCE BREACH ALERT" else "SECURED IN SAFE ZONE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Location Info and Brief coordinates Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Location Status Icon",
                        tint = if (isBreached) MaterialTheme.colorScheme.error else Color(0xFF4CAF50),
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBreached) "Status: Critical Safety Boundary Violation!" else "Status: Registered Safe & Sound",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = child?.statusText ?: "Analyzing surrounding...",
                            fontSize = 12.sp,
                            color = if (isBreached) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Real-Time GPS Simulator Console (For Parents testing of safety borders)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.CompassCalibration,
                                contentDescription = "Simulate",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Real-Time GPS Sandbox Controller",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Interactive Test",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = "Teleport child's node to test instant geofence trigger alerts in safe boundaries vs restricted areas.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Quick Teleport presets row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.updateSimulatedChildLocation(37.7749, -122.4194) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Safe Home", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.updateSimulatedChildLocation(37.7894, -122.4012) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Middle School", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.updateSimulatedChildLocation(37.7654, -122.4289) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Skatepark 🚫", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.08f))

                    // Sliders for dynamic glide motion
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Latitude Control", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${String.format("%.4f", childLat)}° N", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = childLat.toFloat(),
                            onValueChange = { viewModel.updateSimulatedChildLocation(it.toDouble(), childLon) },
                            valueRange = 37.7600f..37.7950f,
                            modifier = Modifier.height(24.dp).testTag("latitude_slider")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Longitude Control", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("${String.format("%.4f", childLon)}° W", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = childLon.toFloat(),
                            onValueChange = { viewModel.updateSimulatedChildLocation(childLat, it.toDouble()) },
                            valueRange = -122.4350f..-122.4000f,
                            modifier = Modifier.height(24.dp).testTag("longitude_slider")
                        )
                    }
                }
            }
        }

        // Expandable Geofence Alert setup Form Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = ButtonDefaults.outlinedButtonBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isCreatorExpanded = !isCreatorExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add geofence icon",
                                tint = MaterialTheme.colorScheme.primaryContainer
                            )
                            Text(
                                text = "Setup Geofencing Alert Guard",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Icon(
                            imageVector = if (isCreatorExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand creator option",
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }

                    AnimatedVisibility(
                        visible = isCreatorExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = newGfName,
                                onValueChange = { newGfName = it },
                                label = { Text("Boundary Name (e.g. Public Library)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_geofence_name"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )

                            // Type Selection: Safe Haven vs Restricted Area
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { newGfIsSafe = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (newGfIsSafe) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (newGfIsSafe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (newGfIsSafe) Icon(Icons.Default.Check, "Selected", modifier = Modifier.size(16.dp))
                                        Text("Safe Haven", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { newGfIsSafe = false },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!newGfIsSafe) Color(0xFFC62828) else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (!newGfIsSafe) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (!newGfIsSafe) Icon(Icons.Default.Check, "Selected", modifier = Modifier.size(16.dp))
                                        Text("Restricted Zone", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Preset Coordinates selection
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Map Coordinates Preset:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)

                                Button(
                                    onClick = {
                                        // Set to current Child coordinates
                                        newGfLat = childLat
                                        newGfLon = childLon
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("Snap to Child", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        newGfLat = 37.7815
                                        newGfLon = -122.4110
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.height(28.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("Downtown", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Sliders for dynamic coordinate placement
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Alert Lat Location", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${String.format("%.4f", newGfLat)}° N", fontSize = 11.sp, color = MaterialTheme.colorScheme.primaryContainer)
                                }
                                Slider(
                                    value = newGfLat.toFloat(),
                                    onValueChange = { newGfLat = it.toDouble() },
                                    valueRange = 37.7600f..37.7950f,
                                    modifier = Modifier.height(24.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Alert Lon Location", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${String.format("%.4f", newGfLon)}° W", fontSize = 11.sp, color = MaterialTheme.colorScheme.primaryContainer)
                                }
                                Slider(
                                    value = newGfLon.toFloat(),
                                    onValueChange = { newGfLon = it.toDouble() },
                                    valueRange = -122.4350f..-122.4000f,
                                    modifier = Modifier.height(24.dp)
                                )
                            }

                            // Radius slider
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Detection Sensitivity Radius", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${newGfRadius.toInt()} meters", fontSize = 11.sp, color = MaterialTheme.colorScheme.primaryContainer)
                                }
                                Slider(
                                    value = newGfRadius.toFloat(),
                                    onValueChange = { newGfRadius = it.toDouble() },
                                    valueRange = 50.0f..400.0f,
                                    modifier = Modifier.height(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    viewModel.addNewGeofence(
                                        name = newGfName,
                                        lat = newGfLat,
                                        lon = newGfLon,
                                        radiusMeters = newGfRadius,
                                        isSafeZone = newGfIsSafe
                                    )
                                    // Reset & Collapse
                                    newGfName = ""
                                    isCreatorExpanded = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("deploy_geofence_button")
                            ) {
                                Icon(Icons.Default.Security, "Shield", modifier = Modifier.padding(end = 8.dp))
                                Text("Engage Geofence Guard Alerts", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Saved geofences section label
        item {
            Text(
                text = "ACTIVE GEOFENCING SECURITY MATRIX",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        // List of geofence regions
        items(geofences, key = { it.id }) { geofence ->
            GeofenceRow(
                geofence = geofence,
                onResolve = { viewModel.resolveGeofenceBreach(geofence.id) }
            )
        }
    }
}

@Composable
fun GeofenceRow(
    geofence: Geofence,
    onResolve: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (geofence.isViolated) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (geofence.isViolated) {
                                MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                            } else if (geofence.isSafeZone) {
                                Color(0xFFE8F5E9)
                            } else {
                                Color(0xFFFFF3E0)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (geofence.isViolated) {
                            Icons.Default.Dangerous
                        } else if (geofence.isSafeZone) {
                            Icons.Default.Home
                        } else {
                            Icons.Default.Terrain
                        },
                        contentDescription = geofence.name,
                        tint = if (geofence.isViolated) {
                            MaterialTheme.colorScheme.error
                        } else if (geofence.isSafeZone) {
                            Color(0xFF2E7D32)
                        } else {
                            Color(0xFFE65100)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = geofence.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (geofence.isViolated) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Radius: ${geofence.radiusMeters.toInt()}m • ${if (geofence.isSafeZone) "Safe Haven" else "Restrained Area"}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (geofence.isViolated) {
                Button(
                    onClick = onResolve,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("resolve_breach_${geofence.id}")
                ) {
                    Text("Clear", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (geofence.isSafeZone) Color(0xFFE8F5E9) else Color(0xFFECEFF1)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Active monitor",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (geofence.isSafeZone) Color(0xFF2E7D32) else Color(0xFF37474F)
                    )
                }
            }
        }
    }
}
