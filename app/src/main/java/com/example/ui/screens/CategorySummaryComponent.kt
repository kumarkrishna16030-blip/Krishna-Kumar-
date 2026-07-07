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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

data class CategorySummaryInfo(
    val categoryName: String,
    val minutesUsed: Int,
    val limitMinutes: Int,
    val colorHex: String,
    val topApps: List<Pair<String, Int>>,
    val icon: ImageVector
)

@Composable
fun CategorySummaryComponent(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    // Dynamic List of Categories that local UI state manages to support high-fidelity interactive simulation
    var categoriesState by remember {
        mutableStateOf(
            listOf(
                CategorySummaryInfo(
                    categoryName = "Games",
                    minutesUsed = 45,
                    limitMinutes = 60,
                    colorHex = "#FF7043",
                    topApps = listOf("Minecraft" to 25, "Roblox" to 15, "Brawl Stars" to 5),
                    icon = Icons.Default.VideogameAsset
                ),
                CategorySummaryInfo(
                    categoryName = "Social Media",
                    minutesUsed = 60,
                    limitMinutes = 45,
                    colorHex = "#5C6BC0",
                    topApps = listOf("Instagram" to 35, "TikTok" to 20, "Snapchat" to 5),
                    icon = Icons.Default.Groups
                ),
                CategorySummaryInfo(
                    categoryName = "Entertainment",
                    minutesUsed = 50,
                    limitMinutes = 90,
                    colorHex = "#26C6DA",
                    topApps = listOf("YouTube Kids" to 30, "Netflix" to 15, "Disney+" to 5),
                    icon = Icons.Default.PlayCircleOutline
                ),
                CategorySummaryInfo(
                    categoryName = "Education",
                    minutesUsed = 40,
                    limitMinutes = 120,
                    colorHex = "#66BB6A",
                    topApps = listOf("Duolingo" to 25, "Khan Academy" to 10, "SoloLearn" to 5),
                    icon = Icons.Default.School
                ),
                CategorySummaryInfo(
                    categoryName = "Browsers",
                    minutesUsed = 15,
                    limitMinutes = 30,
                    colorHex = "#AB47BC",
                    topApps = listOf("Google Chrome" to 10, "Safari" to 5),
                    icon = Icons.Default.Language
                )
            )
        )
    }

    var expandedCategoryName by remember { mutableStateOf<String?>(null) }
    var activeCategoryFilter by remember { mutableStateOf("ALL") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_summary_dashboard_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with Security / Chart Icon and Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = "Category Tracker",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Device Category Analyzer",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Live screentime classification updates",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                // Status Indicator Badge
                val totalUsed = categoriesState.sumOf { it.minutesUsed }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${totalUsed}m Total",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Simulation Controls & Info Quick Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Demo Mode: Simulate live device traffic",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Reset Button
                    IconButton(
                        onClick = {
                            categoriesState = categoriesState.map {
                                when (it.categoryName) {
                                    "Games" -> it.copy(minutesUsed = 45)
                                    "Social Media" -> it.copy(minutesUsed = 30) // lowered to resolve violation
                                    "Entertainment" -> it.copy(minutesUsed = 50)
                                    "Education" -> it.copy(minutesUsed = 40)
                                    "Browsers" -> it.copy(minutesUsed = 15)
                                    else -> it
                                }
                            }
                            viewModel.postToastMessage("Simulation state reset successfully.")
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("reset_category_simulation_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Simulation",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Feed traffic button
                    Button(
                        onClick = {
                            // Pick a random category to add 5 minutes to
                            val randomCat = categoriesState.random()
                            categoriesState = categoriesState.map {
                                if (it.categoryName == randomCat.categoryName) {
                                    val updatedUsed = it.minutesUsed + 5
                                    // Check if we breached dynamic limit
                                    if (updatedUsed == it.limitMinutes + 5 || updatedUsed == it.limitMinutes) {
                                        viewModel.postToastMessage("⚠️ Children Device Warning: ${it.categoryName} has reached limits!")
                                    }
                                    
                                    // Also edit top app's timer
                                    val updatedApps = it.topApps.mapIndexed { idx, pair ->
                                        if (idx == 0) pair.first to (pair.second + 5) else pair
                                    }
                                    it.copy(minutesUsed = updatedUsed, topApps = updatedApps)
                                } else {
                                    it
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("simulate_traffic_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Simulate App Activity", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Filtering Chips (ALL vs VIOLATED vs ENCOURAGED)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("ALL", "RESTRICTED / EXCEEDED", "EDUCATION").forEach { filterOption ->
                    val isSelected = activeCategoryFilter == filterOption
                    val isEncouraged = filterOption == "EDUCATION"
                    val isViolated = filterOption == "RESTRICTED / EXCEEDED"
                    
                    val chipBg = when {
                        isSelected && isViolated -> MaterialTheme.colorScheme.errorContainer
                        isSelected && isEncouraged -> Color(0xFFE8F5E9)
                        isSelected -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }

                    val chipTextCol = when {
                        isSelected && isViolated -> MaterialTheme.colorScheme.onErrorContainer
                        isSelected && isEncouraged -> Color(0xFF2E7D32)
                        isSelected -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(chipBg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) chipTextCol.copy(alpha = 0.3f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { activeCategoryFilter = filterOption }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("cat_filter_chip_$filterOption"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filterOption,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = chipTextCol
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // List of Categories
            val filteredCategories = categoriesState.filter {
                when (activeCategoryFilter) {
                    "RESTRICTED / EXCEEDED" -> it.minutesUsed >= it.limitMinutes
                    "EDUCATION" -> it.categoryName == "Education"
                    else -> true
                }
            }

            if (filteredCategories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No categories match the active filter.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredCategories.forEach { category ->
                        CategorySummaryRow(
                            category = category,
                            isExpanded = expandedCategoryName == category.categoryName,
                            onToggleExpand = {
                                expandedCategoryName = if (expandedCategoryName == category.categoryName) {
                                    null
                                } else {
                                    category.categoryName
                                }
                            },
                            onUpdateLimit = { newLimit ->
                                categoriesState = categoriesState.map {
                                    if (it.categoryName == category.categoryName) {
                                        it.copy(limitMinutes = newLimit)
                                    } else {
                                        it
                                    }
                                }
                                viewModel.postToastMessage("Updated daily limit for ${category.categoryName} to $newLimit mins.")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySummaryRow(
    category: CategorySummaryInfo,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onUpdateLimit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = (category.minutesUsed.toFloat() / category.limitMinutes.toFloat()).coerceIn(0f, 1f)
    val color = parseHexColor(category.colorHex, MaterialTheme.colorScheme.primary)
    val isOverLimit = category.minutesUsed >= category.limitMinutes

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isOverLimit) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
            )
            .border(
                width = 1.dp,
                color = if (isOverLimit) MaterialTheme.colorScheme.error.copy(alpha = 0.25f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onToggleExpand() }
            .padding(14.dp)
            .testTag("category_row_${category.categoryName}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = category.categoryName,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = category.categoryName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (isOverLimit) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.error)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "LIMIT EXCEEDED",
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        } else if (category.categoryName == "Education") {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ENCOURAGED",
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Used: ${category.minutesUsed}m / ${category.limitMinutes}m standard limit",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Show Less" else "Show Details",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress Indication Bar
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        // Expansions (Showing granular top apps used and limits administrator controls)
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Granular Apps Breakdown List Title
                Text(
                    text = "Top Device Applications Breakdown:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    category.topApps.forEach { (appName, appUsageMinutes) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = appName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "${appUsageMinutes}m activity today",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Configure Limit Section
                var limitSliderValue by remember(category.limitMinutes) { mutableStateOf(category.limitMinutes.toFloat()) }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Admin Daily Limit Override",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${limitSliderValue.toInt()} min/day",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = color
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Slider(
                            value = limitSliderValue,
                            onValueChange = { limitSliderValue = it },
                            onValueChangeFinished = {
                                onUpdateLimit(limitSliderValue.toInt())
                            },
                            valueRange = 15f..180f,
                            steps = 10,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("limit_slider_${category.categoryName}"),
                            colors = SliderDefaults.colors(
                                thumbColor = color,
                                activeTrackColor = color,
                                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                        
                        // Action Override Quick increment button
                        TextButton(
                            onClick = {
                                val currentVal = limitSliderValue.toInt()
                                if (currentVal >= 15 && currentVal < 180) {
                                    val nextVal = currentVal + 15
                                    limitSliderValue = nextVal.toFloat()
                                    onUpdateLimit(nextVal)
                                }
                            },
                            modifier = Modifier.testTag("quick_add_limit_${category.categoryName}")
                        ) {
                            Text("+15m", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
                        }
                    }
                }
            }
        }
    }
}
