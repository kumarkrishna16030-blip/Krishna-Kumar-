package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.DayScreentime
import com.example.ui.CatScreentime

fun parseHexColor(hex: String, default: Color = Color.Gray): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        default
    }
}

@Composable
fun ScreentimeChartComponent(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val history by viewModel.screentimeHistory.collectAsState()
    val child by viewModel.childProfile.collectAsState()

    // Interactive selections - simulates Recharts tooltips
    var selectedDayIndex by remember { mutableStateOf(6) } // Default to latest day (Monday)
    val selectedDay = history.getOrNull(selectedDayIndex)

    // Interactive legend multi-series toggles - mimics Recharts legend click filtering
    val allCategories = listOf("Games", "Social Media", "Entertainment", "Education")
    val visibleCategories = remember { mutableStateListOf(*allCategories.toTypedArray()) }

    // Chart dimensions constants
    val maxMinutes = 300f
    val gridLinesCount = 4

    // Sandboxing states for live testing of screentime
    var selectedSimCategory by remember { mutableStateOf("Games") }
    var changeAmount by remember { mutableStateOf(15) }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .testTag("screentime_recharts_component"),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Last 7 Days Screen Usage",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "App category analytics (Recharts Engine)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "INTERACTIVE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Interactive Category Filter Legends Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val colors = listOf("#FF7043", "#5C6BC0", "#26C6DA", "#66BB6A")
                allCategories.forEachIndexed { idx, category ->
                    val isVisible = visibleCategories.contains(category)
                    val colorHex = colors.getOrElse(idx) { "#9E9E9E" }
                    val categoryColor = parseHexColor(colorHex)

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isVisible) categoryColor.copy(alpha = 0.15f) else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (isVisible) categoryColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                if (isVisible) {
                                    if (visibleCategories.size > 1) {
                                        visibleCategories.remove(category)
                                    }
                                } else {
                                    visibleCategories.add(category)
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("legend_toggle_${category.replace(" ", "_")}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isVisible) categoryColor else Color.Gray)
                        )
                        Text(
                            text = category,
                            fontSize = 10.sp,
                            fontWeight = if (isVisible) FontWeight.Bold else FontWeight.Normal,
                            color = if (isVisible) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            // Main Bar Chart Frame
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Y-Axis Labels
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(36.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text("300m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                    Text("200m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                    Text("100m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                    Text("0m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(18.dp)) // padding space aligned with day names
                }

                // Chart Columns Viewport
                Column(modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.weight(1f)) {
                        // 1. Gridlines background
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val gridSpacing = h / (gridLinesCount - 1)
                            val dashStyle = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                            for (i in 0 until gridLinesCount) {
                                val y = i * gridSpacing
                                drawLine(
                                    color = Color.White.copy(alpha = 0.08f),
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    pathEffect = dashStyle,
                                    strokeWidth = 2f
                                )
                            }
                        }

                        // 2. Bar columns and selection rings
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            history.forEachIndexed { index, day ->
                                val isSelected = index == selectedDayIndex
                                val totalMin = day.categories.sumOf {
                                    if (visibleCategories.contains(it.category)) it.minutes else 0
                                }

                                // Interactive Day Container column
                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(1f)
                                        .testTag("chart_column_$index")
                                        .clickable { selectedDayIndex = index },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .weight(1f)
                                            .width(28.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        // Interactive hover visual marker (Recharts styling)
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .width(24.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.07f))
                                                    .border(
                                                        width = 1.dp,
                                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                            )
                                        }

                                        // Draw stacked bar parts dynamically
                                        Column(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(16.dp),
                                            verticalArrangement = Arrangement.Bottom
                                        ) {
                                            // Top spacer to align relative heights
                                            val nonVisibleAdjustment = day.categories.sumOf {
                                                if (!visibleCategories.contains(it.category)) it.minutes else 0
                                            }
                                            val renderRatio = (totalMin.toFloat() / maxMinutes).coerceIn(0f, 1f)
                                            val finalHeightPct = if (renderRatio > 0.02f) renderRatio else 0.02f

                                            val spacerWeight = 1f - finalHeightPct
                                            if (spacerWeight > 0f) {
                                                Spacer(modifier = Modifier.weight(spacerWeight))
                                            }

                                            // Actual stacks
                                            day.categories.forEach { cat ->
                                                if (visibleCategories.contains(cat.category)) {
                                                    val categoryWeight = if (totalMin > 0) cat.minutes.toFloat() / totalMin.toFloat() else 0f
                                                    val categoryColor = parseHexColor(cat.colorHex)

                                                    if (categoryWeight > 0f) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .weight(categoryWeight)
                                                                .clip(RoundedCornerShape(3.dp))
                                                                .background(categoryColor)
                                                        )
                                                        Spacer(modifier = Modifier.height(1.5.dp)) // split separator
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Day Labels row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        history.forEachIndexed { index, day ->
                            val isSelected = index == selectedDayIndex
                            Text(
                                text = day.dayName,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedDayIndex = index }
                            )
                        }
                    }
                }
            }

            // Recharts-inspired Interactive Live Tooltip Panel
            AnimatedContent(
                targetState = selectedDay,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "tooltip"
            ) { targetDay ->
                if (targetDay != null) {
                    val fullMin = targetDay.categories.sumOf {
                        if (visibleCategories.contains(it.category)) it.minutes else 0
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Day detail",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Cursor Details: ${targetDay.dayName} (${targetDay.dateLabel})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "$fullMin mins tracked",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (fullMin > 180) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }

                            // Horizontal progression split
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                targetDay.categories.forEach { cat ->
                                    if (visibleCategories.contains(cat.category) && cat.minutes > 0) {
                                        val weight = cat.minutes.toFloat() / fullMin.coerceAtLeast(1).toFloat()
                                        val color = parseHexColor(cat.colorHex)
                                        if (weight > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .weight(weight)
                                                    .background(color)
                                            )
                                        }
                                    }
                                }
                            }

                            // Dynamic Categories stats list
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                targetDay.categories.forEach { cat ->
                                    val isVisible = visibleCategories.contains(cat.category)
                                    val color = parseHexColor(cat.colorHex)

                                    Column(
                                        horizontalAlignment = Alignment.Start,
                                        modifier = Modifier
                                            .alpha(if (isVisible) 1f else 0.4f)
                                            .testTag("tooltip_stat_${cat.category.replace(" ", "_")}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                            )
                                            Text(
                                                text = cat.category,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                        Text(
                                            text = "${cat.minutes}m",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Real-Time Screentime Simulator Module
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PunchClock,
                                contentDescription = "Screentime control",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Screentime Guard Simulator",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Interactive Live Data",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Simulated selection of categories to mutate screen time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        allCategories.forEach { category ->
                            val isSelected = selectedSimCategory == category
                            Button(
                                onClick = { selectedSimCategory = category },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp)
                                    .testTag("sim_select_$category")
                            ) {
                                Text(text = category, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    // Sandbox action bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.simulateAppScreentime(selectedSimCategory, changeAmount) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("sim_add_screentime_button")
                        ) {
                            Icon(Icons.Default.Add, "Add minutes", modifier = Modifier.size(14.dp))
                            Text("Add +$changeAmount mins", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.simulateAppScreentime(selectedSimCategory, -changeAmount) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("sim_sub_screentime_button")
                        ) {
                            Icon(Icons.Default.Remove, "Remove minutes", modifier = Modifier.size(14.dp))
                            Text("Remove -$changeAmount mins", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
