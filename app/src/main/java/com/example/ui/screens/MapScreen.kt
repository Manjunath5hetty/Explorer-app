package com.example.ui.screens

import androidx.compose.animation.core.*
import com.example.ui.theme.SOSCrimson
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SavedPlace
import com.example.viewmodel.ExplorerViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun MapScreen(viewModel: ExplorerViewModel) {
    val activeRegionId by viewModel.activeRegionId.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val places by viewModel.filteredPlaces.collectAsState()
    val activeSOS by viewModel.activeSOS.collectAsState()
    val mapLat by viewModel.mapLat.collectAsState()
    val mapLng by viewModel.mapLng.collectAsState()

    var selectedPlaceOnMap by remember { mutableStateOf<SavedPlace?>(null) }
    var mapScale by remember { mutableStateOf(1.2f) }
    var compassRotation by remember { mutableStateOf(45f) }

    val coroutineScope = rememberCoroutineScope()

    // Pulse animation for user dot and active SOS
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    // Simulating gentle compass rotation on map movement
    LaunchedEffect(activeRegionId) {
        compassRotation = (15..90).random().toFloat()
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = if (primaryColor == Color(0xFF1E5631)) Color(0xFFE2EBE5) else Color(0xFF1C271E)
    val parkColor = if (primaryColor == Color(0xFF1E5631)) Color(0xFFE2F0D9) else Color(0xFF192A1C)
    val lakeColor = if (primaryColor == Color(0xFF1E5631)) Color(0xFFD3E5F5) else Color(0xFF152A3A)
    val streetStroke = 6f

    Box(modifier = Modifier.fillMaxSize()) {
        // Styled Interactive Vector Map Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(if (MaterialTheme.colorScheme.primary == Color(0xFF1E5631)) Color(0xFFF1F8F5) else Color(0xFF111813))
                .pointerInput(activeRegionId) {
                    detectTapGestures { offset ->
                        // Simulate selecting random nearby coordinates or checking marker taps
                        // To keep it clean, we check if tap is near any of the predefined POI coordinate offsets
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val centerX = canvasWidth / 2f
                        val centerY = canvasHeight / 2f

                        val tappedPlace = places.firstOrNull { place ->
                            val dx = (place.lat - mapLat) * 8000f * mapScale
                            val dy = (place.lng - mapLng) * 8000f * mapScale
                            val markerX = centerX + dx.toFloat()
                            val markerY = centerY - dy.toFloat()
                            val dist = sqrtOf((offset.x - markerX) * (offset.x - markerX) + (offset.y - markerY) * (offset.y - markerY))
                            dist < 60f // 60px tap radius
                        }
                        selectedPlaceOnMap = tappedPlace
                    }
                }
        ) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f

            // Vertical streets
            for (i in -4..4) {
                val x = centerX + (i * 220f * mapScale)
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = streetStroke
                )
            }

            // Horizontal streets
            for (i in -6..6) {
                val y = centerY + (i * 220f * mapScale)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = streetStroke
                )
            }

            when (activeRegionId) {
                "bangalore" -> {
                    // Cubbon Park & Ulsoor Lake
                    drawRect(
                        color = parkColor,
                        topLeft = Offset(centerX - 350f * mapScale, centerY - 250f * mapScale),
                        size = Size(180f * mapScale, 300f * mapScale)
                    )
                    drawCircle(
                        color = lakeColor,
                        radius = 120f * mapScale,
                        center = Offset(centerX + 300f * mapScale, centerY + 200f * mapScale)
                    )
                }
                "paris" -> {
                    // Seine River
                    drawLine(
                        color = lakeColor,
                        start = Offset(0f, centerY + 100f * mapScale),
                        end = Offset(size.width, centerY - 300f * mapScale),
                        strokeWidth = 100f * mapScale
                    )
                    // Champ de Mars park
                    drawRect(
                        color = parkColor,
                        topLeft = Offset(centerX - 100f * mapScale, centerY + 150f * mapScale),
                        size = Size(120f * mapScale, 200f * mapScale)
                    )
                }
                "tokyo" -> {
                    // Yoyogi Park & Imperial Palace Lake
                    drawCircle(
                        color = parkColor,
                        radius = 200f * mapScale,
                        center = Offset(centerX - 250f * mapScale, centerY - 150f * mapScale)
                    )
                    drawCircle(
                        color = lakeColor,
                        radius = 150f * mapScale,
                        center = Offset(centerX + 400f * mapScale, centerY - 50f * mapScale)
                    )
                }
                "london" -> {
                    // River Thames
                    drawLine(
                        color = lakeColor,
                        start = Offset(0f, centerY - 50f * mapScale),
                        end = Offset(size.width, centerY + 180f * mapScale),
                        strokeWidth = 90f * mapScale
                    )
                    // Hyde Park
                    drawRect(
                        color = parkColor,
                        topLeft = Offset(centerX - 400f * mapScale, centerY - 300f * mapScale),
                        size = Size(250f * mapScale, 200f * mapScale)
                    )
                }
                "new_york" -> {
                    // Central Park (Giant rectangle)
                    drawRect(
                        color = parkColor,
                        topLeft = Offset(centerX - 150f * mapScale, centerY - 500f * mapScale),
                        size = Size(300f * mapScale, 450f * mapScale)
                    )
                }
            }

            // 3. Draw Place Markers from Database
            places.forEach { place ->
                val dx = (place.lat - mapLat) * 8000f * mapScale
                val dy = (place.lng - mapLng) * 8000f * mapScale
                val markerOffset = Offset(centerX + dx.toFloat(), centerY - dy.toFloat())

                // Draw outer circle accent
                val pinColor = when (place.category) {
                    "Food" -> Color(0xFFE65100) // Orange
                    "Tourist" -> Color(0xFF0D47A1) // Blue
                    "Stay" -> Color(0xFF33691E) // Green
                    else -> Color(0xFF37474F)
                }

                drawCircle(
                    color = pinColor,
                    radius = 22f,
                    center = markerOffset
                )

                drawCircle(
                    color = Color.White,
                    radius = 12f,
                    center = markerOffset
                )

                drawCircle(
                    color = pinColor,
                    radius = 6f,
                    center = markerOffset
                )
            }

            // 4. Draw User GPS Location Dot (Active pulsing center)
            val userDotColor = Color(0xFF2E7D32)
            drawCircle(
                color = userDotColor.copy(alpha = 0.2f),
                radius = pulseRadius,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = Color.White,
                radius = 16f,
                center = Offset(centerX, centerY)
            )
            drawCircle(
                color = userDotColor,
                radius = 10f,
                center = Offset(centerX, centerY)
            )

            // 5. Pulse safety distress glowing halo if active SOS
            if (activeSOS != null) {
                drawCircle(
                    color = Color.Red.copy(alpha = 0.3f),
                    radius = pulseRadius * 2.5f,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 8f)
                )
            }
        }

        // --- Bottom Sheet Place Summary details Card ---
        selectedPlaceOnMap?.let { place ->
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .testTag("map_place_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when (place.category) {
                                    "Food" -> Color(0xFFFFF3E0)
                                    "Tourist" -> Color(0xFFE3F2FD)
                                    else -> Color(0xFFF1F8E9)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (place.category) {
                                "Food" -> Icons.Default.Restaurant
                                "Tourist" -> Icons.Default.PhotoCamera
                                else -> Icons.Default.Hotel
                            },
                            contentDescription = place.category,
                            tint = when (place.category) {
                                "Food" -> Color(0xFFE65100)
                                "Tourist" -> Color(0xFF0D47A1)
                                else -> Color(0xFF33691E)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = place.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${place.subcategory} • Rating: ★ ${place.rating}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = place.address,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { selectedPlaceOnMap = null },
                        modifier = Modifier.testTag("close_summary_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close details")
                    }
                }
            }
        }

        // --- Top Row Information Widgets (Online, City status, zoom controls) ---
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // City / Online Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Active City Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Active City",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeRegionId.replace("_", " ").uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Online/Offline simulation badge
                Surface(
                    modifier = Modifier.clickable { viewModel.toggleOnline() },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isOnline) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                    contentColor = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) Color.Green else Color.White)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isOnline) "ONLINE" else "OFFLINE CACHE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Real GPS status telemetry overlay
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "GPS Lat: ${String.format("%.5f", mapLat)}  |  Lng: ${String.format("%.5f", mapLng)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "H3 Cell: 8530e137fffffff",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // --- Side Compass Widget ---
        Card(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .size(54.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            onClick = { compassRotation = (0..359).random().toFloat() }
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = "Compass Needle",
                    tint = Color(0xFFD32F2F),
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer(rotationZ = compassRotation)
                )
            }
        }

        // --- Side Map Zoom Controllers ---
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { if (mapScale < 2.0f) mapScale += 0.2f },
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom In")
            }

            FloatingActionButton(
                onClick = { if (mapScale > 0.6f) mapScale -= 0.2f },
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom Out")
            }
        }

        // --- Giant Floating SOS Button ---
        SOSButtonOverlay(viewModel = viewModel, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

// Simple absolute value square root implementation avoiding importing complete math
private fun sqrtOf(value: Float): Float {
    return java.lang.Math.sqrt(value.toDouble()).toFloat()
}

@Composable
fun SOSButtonOverlay(viewModel: ExplorerViewModel, modifier: Modifier = Modifier) {
    var isPressing by remember { mutableStateOf(false) }
    var pressProgress by remember { mutableStateOf(0f) }
    val activeSOS by viewModel.activeSOS.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    if (activeSOS == null) {
        // Red Emergency trigger FAB
        Box(
            modifier = modifier
                .padding(bottom = 120.dp)
                .size(76.dp),
            contentAlignment = Alignment.Center
        ) {
            // Circular countdown track while holding
            if (isPressing) {
                CircularProgressIndicator(
                    progress = { pressProgress },
                    color = Color.Red,
                    strokeWidth = 4.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Button(
                onClick = {
                    // Start press countdown sequence!
                    coroutineScope.launch {
                        isPressing = true
                        for (i in 1..30) {
                            if (!isPressing) break
                            pressProgress = i / 30f
                            delay(100) // 3 seconds hold
                        }
                        if (isPressing) {
                            viewModel.triggerSOS("Emergency! GPS SOS Triggered on Map Tab.")
                            isPressing = false
                            pressProgress = 0f
                        }
                    }
                },
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                try {
                                    isPressing = true
                                    pressProgress = 0f
                                    awaitRelease()
                                } finally {
                                    isPressing = false
                                    pressProgress = 0f
                                }
                            }
                        )
                    }
                    .testTag("sos_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SOSCrimson),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Emergency,
                        contentDescription = "SOS Button",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "SOS",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
