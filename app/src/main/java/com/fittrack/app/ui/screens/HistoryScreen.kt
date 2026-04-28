package com.fittrack.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.fittrack.app.data.entity.RunLog
import com.fittrack.app.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Suppress("UNUSED_PARAMETER")
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel = viewModel()
) {
    val allLogs by viewModel.allRunLogs.collectAsState(initial = emptyList())
    val weeklyRuns by viewModel.getWeeklyRunLogs().collectAsState(initial = emptyList())
    val weeklyWalkDist by viewModel.getWeeklyWalkDistance().collectAsState(initial = 0f)
    val weeklyRunDist by viewModel.getWeeklyRunDistance().collectAsState(initial = 0f)
    val weeklyGoal by viewModel.weeklyGoalKm.collectAsState()

    val totalWeeklyDistance = weeklyRuns.sumOf { it.distanceKm.toDouble() }.toFloat()
    val progress = (totalWeeklyDistance / weeklyGoal).coerceIn(0f, 1f)

    // Filter tabs: 0 = All, 1 = Walking, 2 = Running
    var selectedTab by remember { mutableIntStateOf(0) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val filteredLogs = when (selectedTab) {
        1 -> allLogs.filter { it.activityType == "WALK" }
        2 -> allLogs.filter { it.activityType == "RUN" }
        else -> allLogs
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with edit button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Weekly Progress", style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { showGoalDialog = true }) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit Goal",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Progress Ring
            Box(modifier = Modifier.size(120.dp)) {
                val circleColor = MaterialTheme.colorScheme.surfaceVariant
                val progressColor = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = circleColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = progressColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge)
                    Text("of Goal", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Weekly breakdown
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Total", style = MaterialTheme.typography.titleMedium)
                Text(
                    String.format("%.1f km", totalWeeklyDistance),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Goal: ${String.format("%.0f", weeklyGoal)} km",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚶 ", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        String.format("%.1f km", weeklyWalkDist),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4CAF50)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏃 ", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        String.format("%.1f km", weeklyRunDist),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFF9800)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Filter Tabs ─────────────────────────────────────
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("All") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("🚶 Walks") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("🏃 Runs") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── Activity History List ────────────────────────────
        if (filteredLogs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (selectedTab) {
                        1 -> "No walking sessions yet.\nStart one from the Run Tracker!"
                        2 -> "No running sessions yet.\nStart one from the Run Tracker!"
                        else -> "No activity recorded yet.\nStart tracking from the Run Tracker!"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn {
                items(filteredLogs) { log ->
                    ActivityHistoryCard(log)
                }
            }
        }
    }

    // ── Edit Goal Dialog ──
    if (showGoalDialog) {
        EditGoalDialog(
            currentGoal = weeklyGoal,
            onDismiss = { showGoalDialog = false },
            onSave = { newGoal ->
                viewModel.updateWeeklyGoal(newGoal)
                showGoalDialog = false
            }
        )
    }
}

@Composable
fun EditGoalDialog(
    currentGoal: Float,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    var goalText by remember { mutableStateOf(String.format("%.0f", currentGoal)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val goal = goalText.toFloatOrNull()
                    if (goal != null && goal > 0) onSave(goal)
                },
                enabled = (goalText.toFloatOrNull() ?: 0f) > 0f
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text("Edit Weekly Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Set your weekly distance target (km)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it },
                    label = { Text("Goal (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

@Composable
fun ActivityHistoryCard(log: RunLog) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        .format(Date(log.dateMillis))
    val totalMinutes = log.durationMillis / 60000
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    val durationStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

    val isWalk = log.activityType == "WALK"
    val activityIcon = if (isWalk) "🚶" else "🏃"
    val activityLabel = if (isWalk) "Walk" else "Run"
    val accentColor = if (isWalk) Color(0xFF4CAF50) else Color(0xFFFF9800)

    // Calculate average speed in km/h
    val avgSpeedKmh = if (log.durationMillis > 0) {
        (log.distanceKm / (log.durationMillis / 3600000f))
    } else 0f

    // Parse path points for mini route preview
    val pathPoints = remember(log.pathPointsJson) {
        parsePathPoints(log.pathPointsJson)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top row: activity type + date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(activityIcon, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        activityLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(dateStr, style = MaterialTheme.typography.bodySmall)
            }

            // Mini route preview
            if (pathPoints.size >= 2) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    )
                ) {
                    MiniRouteCanvas(
                        points = pathPoints,
                        color = accentColor,
                        modifier = Modifier.fillMaxSize().padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Distance", style = MaterialTheme.typography.bodySmall)
                    Text(
                        String.format("%.2f km", log.distanceKm),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Duration", style = MaterialTheme.typography.bodySmall)
                    Text(
                        durationStr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Avg Speed", style = MaterialTheme.typography.bodySmall)
                    Text(
                        String.format("%.1f km/h", avgSpeedKmh),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Pace", style = MaterialTheme.typography.bodySmall)
                    Text(
                        String.format("%.1f min/km", log.avgPaceMinPerKm),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Mini route canvas for history cards — simplified version of RouteCanvas
 */
@Composable
fun MiniRouteCanvas(
    points: List<Pair<Double, Double>>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas

        val lats = points.map { it.first }
        val lngs = points.map { it.second }
        val minLat = lats.min()
        val maxLat = lats.max()
        val minLng = lngs.min()
        val maxLng = lngs.max()

        val latRange = (maxLat - minLat).coerceAtLeast(0.0001)
        val lngRange = (maxLng - minLng).coerceAtLeast(0.0001)

        val padding = 8f
        val drawWidth = size.width - padding * 2
        val drawHeight = size.height - padding * 2

        val latScale = drawHeight / latRange
        val lngScale = drawWidth / lngRange
        val scale = minOf(latScale, lngScale)

        val offsetX = padding + (drawWidth - lngRange * scale).toFloat() / 2f
        val offsetY = padding + (drawHeight - latRange * scale).toFloat() / 2f

        fun toPixel(lat: Double, lng: Double): Offset {
            val x = offsetX + ((lng - minLng) * scale).toFloat()
            val y = offsetY + ((maxLat - lat) * scale).toFloat()
            return Offset(x, y)
        }

        val path = Path()
        val start = toPixel(points.first().first, points.first().second)
        path.moveTo(start.x, start.y)
        for (i in 1 until points.size) {
            val pt = toPixel(points[i].first, points[i].second)
            path.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Start/end dots
        drawCircle(color = Color(0xFF4CAF50), radius = 4f, center = start)
        val end = toPixel(points.last().first, points.last().second)
        drawCircle(color = color, radius = 5f, center = end)
    }
}

/**
 * Parse pathPointsJson ("lat,lng;lat,lng;...") into list of pairs.
 */
private fun parsePathPoints(json: String): List<Pair<Double, Double>> {
    if (json.isBlank()) return emptyList()
    return try {
        json.split(";").mapNotNull { point ->
            val parts = point.split(",")
            if (parts.size == 2) {
                val lat = parts[0].toDoubleOrNull()
                val lng = parts[1].toDoubleOrNull()
                if (lat != null && lng != null) Pair(lat, lng) else null
            } else null
        }
    } catch (e: Exception) {
        emptyList()
    }
}
