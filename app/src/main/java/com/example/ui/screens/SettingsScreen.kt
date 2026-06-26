package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OfflineRegion
import com.example.viewmodel.ExplorerViewModel
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(viewModel: ExplorerViewModel) {
    val regions by viewModel.regions.collectAsState()
    val activeRegionId by viewModel.activeRegionId.collectAsState()
    val isHelperMode by viewModel.isHelperModeEnabled.collectAsState()
    val helperRadius by viewModel.helperRadius.collectAsState()
    val incomingAlert by viewModel.incomingHelperAlert.collectAsState()

    // Dialog and Snackbar states
    var showExportDialog by remember { mutableStateOf<String?>(null) }
    var showEraseConfirm by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    // Clear SnackBar over time
    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            delay(4000)
            snackbarMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 56.dp, bottom = 120.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.padding(top = 24.dp)) {
                    Text(
                        text = "Settings & Local Cache",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Configure offline databases, volunteer responder perimeters, and privacy settings",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // --- 1. OFFLINE MAP REGION MANAGER ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("region_manager_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = "Downloads",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Offline Region Manager", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    text = "Pre-bundle map grids and verified POIs for complete offline use",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        regions.forEach { region ->
                            val isActive = activeRegionId == region.id
                            RegionRow(
                                region = region,
                                isActive = isActive,
                                onDownloadClick = { viewModel.downloadRegion(region.id) },
                                onSetActiveClick = {
                                    viewModel.selectCity(region.id)
                                    snackbarMessage = "${region.name} set as active map view!"
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // --- 2. VOLUNTEER HELPER PORTAL (Section 2.6) ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("helper_portal_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VolunteerActivism,
                                        contentDescription = "Helper Mode",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = "Volunteer Helper Mode", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        text = "Receive distress alerts from nearby users",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = isHelperMode,
                                onCheckedChange = { viewModel.setHelperModeEnabled(it) },
                                modifier = Modifier.testTag("helper_mode_switch")
                            )
                        }

                        AnimatedVisibility(visible = isHelperMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.Green)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ACTIVE: Scanning for local distress beacons...",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }

                                Text(
                                    text = "Alert perimeter: ${helperRadius}m",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(500, 1000, 2000, 5000).forEach { radius ->
                                        OutlinedButton(
                                            onClick = { viewModel.setHelperRadius(radius) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (helperRadius == radius) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent
                                            ),
                                            contentPadding = PaddingValues(2.dp)
                                        ) {
                                            Text(
                                                text = if (radius >= 1000) "${radius / 1000}km" else "${radius}m",
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                // Nearby simulated distress alert pops up (Privacy Design page 6)
                                incomingAlert?.let { alert ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("helper_incoming_alert"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C0E0E)),
                                        border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.EmergencyShare,
                                                        contentDescription = "Distress nearby",
                                                        tint = Color.Red,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "DISTRESS SIGNAL DETECTED",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Red
                                                    )
                                                }

                                                IconButton(onClick = { viewModel.dismissHelperRequest() }, modifier = Modifier.size(24.dp)) {
                                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Dismiss", tint = Color.Gray)
                                                }
                                            }

                                            Text(
                                                text = "A traveler nearby needs help! Direction: ${alert.distance}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )

                                            Text(
                                                text = "\"${alert.message}\" • Battery: ${alert.battery}%",
                                                fontSize = 12.sp,
                                                color = Color.LightGray
                                            )

                                            // Privacy design notice
                                            Text(
                                                text = "🔒 Privacy: Exact location and identity are hidden until you accept this request to respond.",
                                                fontSize = 10.sp,
                                                color = Color.Gray
                                            )

                                            if (!alert.isAccepted) {
                                                Button(
                                                    onClick = { viewModel.acceptHelperRequest() },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Accept: Respond to Emergency", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                }
                                            } else {
                                                Surface(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFF1B5E20),
                                                    contentColor = Color.White
                                                ) {
                                                    Text(
                                                        text = "ACCEPTED: Navigation coordinates dispatched. Head North-East now!",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- 3. PRIVACY AND CCPA COMPLIANCE (Section 8.3) ---
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("privacy_compliance_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Privacy",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = "Privacy & CCPA Compliance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    text = "Exercise your data privacy rights, export or delete your profile",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // GDPR Export
                        Button(
                            onClick = {
                                viewModel.exportUserData { data ->
                                    showExportDialog = data
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_data_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = "Export")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Export Personal Data (JSON)", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        // GDPR Erase
                        OutlinedButton(
                            onClick = { showEraseConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("erase_data_btn"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.Red),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Erase")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Erase My Account Data (Right to Forget)", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // --- Custom Snackbar Banner overlay ---
        snackbarMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Success", tint = Color.Green)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = msg, fontSize = 14.sp)
                }
            }
        }

        // Export Dialog display
        showExportDialog?.let { json ->
            AlertDialog(
                onDismissRequest = { showExportDialog = null },
                title = { Text("Exported Data (Right to Access)") },
                text = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = json,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.Green,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { showExportDialog = null }) {
                        Text("Done")
                    }
                }
            )
        }

        // Delete Confirm Dialog display
        if (showEraseConfirm) {
            AlertDialog(
                onDismissRequest = { showEraseConfirm = false },
                title = { Text("Confirm Erasure (Right to Erasure)") },
                text = {
                    Text("Are you sure you want to permanently erase all contacts, preferences, and delete your profile? This cannot be undone.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteUserData {
                                showEraseConfirm = false
                                snackbarMessage = "All personal data erased from local databases!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.testTag("confirm_erase_btn")
                    ) {
                        Text("Yes, Erase Everything")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEraseConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun RegionRow(
    region: OfflineRegion,
    isActive: Boolean,
    onDownloadClick: () -> Unit,
    onSetActiveClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = region.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (isActive) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = "${region.size} • ${region.tileCount} tiles",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (region.status == "Downloading") {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { region.progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "${(region.progress * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        when (region.status) {
            "Not Downloaded" -> {
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier.testTag("download_region_${region.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = "Download Region",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            "Downloading" -> {
                IconButton(onClick = {}, enabled = false) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
            "Complete" -> {
                if (!isActive) {
                    Button(
                        onClick = onSetActiveClick,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp).testTag("set_active_region_${region.id}")
                    ) {
                        Text("SET ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Cached",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
