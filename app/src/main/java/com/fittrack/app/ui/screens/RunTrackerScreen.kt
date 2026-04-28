package com.fittrack.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.fittrack.app.location.LocationHelper
import com.fittrack.app.viewmodel.RunTrackerViewModel

@Composable
fun RunTrackerScreen(
    navController: NavController,
    viewModel: RunTrackerViewModel = viewModel()
) {
    val context = LocalContext.current
    val isTracking by viewModel.isTracking.collectAsState()
    val durationMillis by viewModel.durationMillis.collectAsState()
    val distanceKm by viewModel.distanceKm.collectAsState()
    val speedKmh by viewModel.speedKmh.collectAsState()
    val activityMode by viewModel.activityMode.collectAsState()
    val caloriesBurnt by viewModel.caloriesBurnt.collectAsState()
    val pathPoints by viewModel.pathPoints.collectAsState()

    val locationHelper = remember { LocationHelper(context) }

    // Smart UI Colors
    val walkColor = Color(0xFF4CAF50) // Soft Green
    val runColor = Color(0xFFFF5722)  // Energetic Deep Orange
    val accentColor by animateColorAsState(
        targetValue = if (activityMode == "WALK") walkColor else runColor,
        label = "accent"
    )

    // Handle Location Data Flow
    DisposableEffect(Unit) {
        locationHelper.onLocationUpdate = { update ->
            viewModel.updateLocationData(
                update.distanceKm, 
                update.speedKmh, 
                update.latitude, 
                update.longitude
            )
        }
        onDispose { locationHelper.stopTracking() }
    }

    LaunchedEffect(isTracking) {
        if (isTracking) {
            if (ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                locationHelper.startTracking()
            }
        } else {
            locationHelper.stopTracking()
        }
    }

    // Formatting
    val timeString = String.format("%02d:%02d:%02d", 
        (durationMillis / 3600000), 
        (durationMillis / 60000) % 60, 
        (durationMillis / 1000) % 60
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── Route Map Card ──────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                if (pathPoints.size >= 2) {
                    // Draw the actual GPS route
                    RouteCanvas(
                        points = pathPoints,
                        color = accentColor,
                        modifier = Modifier.fillMaxSize().padding(24.dp)
                    )
                } else {
                    // Placeholder when no route data
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = if (isTracking) "📍" else "🗺️",
                            fontSize = 36.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isTracking) "Collecting GPS data..." else "Start tracking to see route",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Status label at bottom
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    color = accentColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isTracking) "● Live Tracking" 
                               else if (pathPoints.isNotEmpty()) "Route Complete" 
                               else "Ready",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Smart Mode Header ────────────────────────────────
        Surface(
            color = accentColor.copy(alpha = 0.15f),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, accentColor)
        ) {
            Text(
                text = if (activityMode == "RUN") "⚡ RUNNING MODE" else "🍃 WALKING MODE",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                color = accentColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = timeString,
            fontSize = 68.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface,
            letterSpacing = (-2).sp
        )

        // ── Stats Row ────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatCard("Distance", String.format("%.2f", distanceKm), "km")
            StatCard("Burned", String.format("%.0f", caloriesBurnt), "kcal", accentColor)
            StatCard("Speed", String.format("%.1f", speedKmh), "km/h")
        }

        Spacer(modifier = Modifier.weight(1f))

        // ── Action Button ────────────────────────────────────
        Button(
            onClick = { viewModel.toggleTracking() },
            modifier = Modifier.size(130.dp),
            shape = CircleShape,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTracking) MaterialTheme.colorScheme.error else accentColor
            )
        ) {
            Text(
                text = if (isTracking) "STOP" else "GO",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * Renders GPS coordinates as a 2D polyline on Canvas.
 * Maps lat/lng to pixel space using bounding box normalization.
 */
@Composable
fun RouteCanvas(
    points: List<Pair<Double, Double>>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas

        // Calculate bounding box
        val lats = points.map { it.first }
        val lngs = points.map { it.second }
        val minLat = lats.min()
        val maxLat = lats.max()
        val minLng = lngs.min()
        val maxLng = lngs.max()

        val latRange = (maxLat - minLat).coerceAtLeast(0.0001)
        val lngRange = (maxLng - minLng).coerceAtLeast(0.0001)

        // Add padding
        val padding = 16f
        val drawWidth = size.width - padding * 2
        val drawHeight = size.height - padding * 2

        // Map coordinates to pixels — maintain aspect ratio
        val latScale = drawHeight / latRange
        val lngScale = drawWidth / lngRange
        val scale = minOf(latScale, lngScale)

        val offsetX = padding + (drawWidth - lngRange * scale).toFloat() / 2f
        val offsetY = padding + (drawHeight - latRange * scale).toFloat() / 2f

        fun toPixel(lat: Double, lng: Double): Offset {
            val x = offsetX + ((lng - minLng) * scale).toFloat()
            val y = offsetY + ((maxLat - lat) * scale).toFloat() // Flip Y axis
            return Offset(x, y)
        }

        // Draw path shadow
        val shadowPath = Path()
        val startShadow = toPixel(points.first().first, points.first().second)
        shadowPath.moveTo(startShadow.x + 2f, startShadow.y + 2f)
        for (i in 1 until points.size) {
            val pt = toPixel(points[i].first, points[i].second)
            shadowPath.lineTo(pt.x + 2f, pt.y + 2f)
        }
        drawPath(
            path = shadowPath,
            color = Color.Black.copy(alpha = 0.1f),
            style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw main path
        val routePath = Path()
        val start = toPixel(points.first().first, points.first().second)
        routePath.moveTo(start.x, start.y)
        for (i in 1 until points.size) {
            val pt = toPixel(points[i].first, points[i].second)
            routePath.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = routePath,
            color = color,
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw start point (green dot)
        drawCircle(
            color = Color(0xFF4CAF50),
            radius = 8f,
            center = start
        )

        // Draw end point (current position)
        val end = toPixel(points.last().first, points.last().second)
        drawCircle(
            color = color,
            radius = 10f,
            center = end
        )
        drawCircle(
            color = Color.White,
            radius = 5f,
            center = end
        )
    }
}

@Composable
fun StatCard(label: String, value: String, unit: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = valueColor)
            Spacer(modifier = Modifier.width(2.dp))
            Text(text = unit, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}