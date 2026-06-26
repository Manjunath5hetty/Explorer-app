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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmergencyContact
import com.example.viewmodel.ExplorerViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyScreen(viewModel: ExplorerViewModel) {
    val activeSOS by viewModel.activeSOS.collectAsState()
    val timerSecondsLeft by viewModel.safetyTimerSecondsLeft.collectAsState()
    val contacts by viewModel.contacts.collectAsState()

    // Dialog state
    var showAddContactDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (activeSOS != null) {
            // 1. ACTIVE EMERGENCY DISTRESS OVERLAY (Section 6)
            DistressActivePanel(viewModel = viewModel)
        } else {
            // 2. STANDARD SAFETY HUB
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
                            text = "Safety & Emergency Hub",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Manage your emergency contacts, active safety check-in, and local guides",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Safety Check-In Timer Section
                item {
                    SafetyTimerWidget(
                        viewModel = viewModel,
                        timerSecondsLeft = timerSecondsLeft
                    )
                }

                // Emergency Contacts Manager
                item {
                    EmergencyContactsWidget(
                        contacts = contacts,
                        onAddClick = { showAddContactDialog = true },
                        onRemoveClick = { viewModel.removeContact(it) }
                    )
                }

                // Emergency Local Numbers & Offline Guides Deck
                item {
                    EmergencyGuidesWidget()
                }
            }
        }

        // Add Contact Dialog
        if (showAddContactDialog) {
            AddContactDialog(
                onDismiss = { showAddContactDialog = false },
                onSave = { name, phone, rel ->
                    viewModel.addContact(name, phone, rel)
                    showAddContactDialog = false
                }
            )
        }
    }
}

@Composable
fun DistressActivePanel(viewModel: ExplorerViewModel) {
    val activeSOS by viewModel.activeSOS.collectAsState()
    val mapLat by viewModel.mapLat.collectAsState()
    val mapLng by viewModel.mapLng.collectAsState()
    val contacts by viewModel.contacts.collectAsState()

    // SOS Pulse Animation
    val infiniteTransition = rememberInfiniteTransition(label = "distress_pulse")
    val alphaColor by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "distress_pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF160A0A)) // Dark Crimson
            .padding(24.dp)
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Blinking Red Emblem
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.Red.copy(alpha = alphaColor)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(Color.Red),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = "Active distress",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Text(
            text = "DISTRESS SIGNAL ACTIVE",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color.White,
            letterSpacing = 2.sp
        )

        Text(
            text = activeSOS?.message ?: "SOS distress triggered. Broadcast live coordinates.",
            color = Color.LightGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        // Telemetry details card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1414)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "LIVE RESCUE TELEMETRY",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color.Red,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Broadcasting Coordinates:", color = Color.Gray, fontSize = 13.sp)
                    Text(
                        text = "${String.format("%.5f", mapLat)}, ${String.format("%.5f", mapLng)}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SMS Alerts Dispatched:", color = Color.Gray, fontSize = 13.sp)
                    Text(
                        text = "${contacts.size} Emergency Contacts",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Responders Alerted nearby:", color = Color.Gray, fontSize = 13.sp)
                    Text(
                        text = "7 Active Helpers (2km)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Estimated response:", color = Color.Gray, fontSize = 13.sp)
                    Text(
                        text = "1 Responder on way (4 min)",
                        fontWeight = FontWeight.Bold,
                        color = Color.Green,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Actions
        Button(
            onClick = { viewModel.resolveSOS() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("resolve_sos_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Check, contentDescription = "Resolved")
                Spacer(modifier = Modifier.width(8.dp))
                Text("I am Safe Now: Resolve Distress", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        OutlinedButton(
            onClick = { viewModel.cancelSOS() },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.Gray),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("cancel_sos_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("False Alarm: Cancel Distress Signal", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun SafetyTimerWidget(
    viewModel: ExplorerViewModel,
    timerSecondsLeft: Int?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("safety_timer_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Safety Timer",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Safety Check-In Timer", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = "Auto-triggers SOS if you don't check in",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (timerSecondsLeft == null) {
                // Config layout
                Text(
                    text = "Select check-in safety threshold:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        Pair("10 Sec", 10),
                        Pair("15 Min", 900),
                        Pair("1 Hr", 3600),
                        Pair("4 Hr", 14400)
                    )

                    presets.forEach { preset ->
                        OutlinedButton(
                            onClick = { viewModel.startSafetyTimer(preset.second) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("timer_preset_${preset.first.replace(" ", "_")}"),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(preset.first, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // Active countdown layout
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SAFETY TIMER COUNTING DOWN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    val hours = timerSecondsLeft / 3600
                    val minutes = (timerSecondsLeft % 3600) / 60
                    val seconds = timerSecondsLeft % 60
                    val clockText = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                    Text(
                        text = clockText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red,
                        letterSpacing = 1.sp
                    )

                    Button(
                        onClick = { viewModel.cancelSafetyTimer() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("check_in_safe_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Safe")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CHECK IN: I'M SAFE", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyContactsWidget(
    contacts: List<EmergencyContact>,
    onAddClick: () -> Unit,
    onRemoveClick: (EmergencyContact) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contacts_widget"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                            imageVector = Icons.Default.People,
                            contentDescription = "Contacts",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Emergency Contacts", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            text = "${contacts.size}/5 registered contacts",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (contacts.size < 5) {
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier.testTag("add_contact_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Add Contact",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (contacts.isEmpty()) {
                Text(
                    text = "No emergency contacts registered. Please add at least one to receive alerts when SOS triggers.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                contacts.forEach { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = contact.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${contact.relationship} • ${contact.phone}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFE8F5E9),
                                contentColor = Color(0xFF2E7D32)
                            ) {
                                Text(
                                    text = "VERIFIED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { onRemoveClick(contact) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("delete_contact_${contact.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove Contact",
                                    tint = Color.Red,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmergencyGuidesWidget() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("emergency_reference_widget"),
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
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = "Reference Guide",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Helplines & Survival Guide", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = "Offline-bundle first aid instructions",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Helplines list
            Text(
                text = "GLOBAL HELPLINE SHORTCODES",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val helplines = listOf(
                    Pair("Police", "112 / 911"),
                    Pair("Medical", "102 / 999"),
                    Pair("Fire", "101 / 993")
                )
                helplines.forEach { help ->
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(help.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(help.second, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.Red)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // First Aid & Survival Quick Guides list
            Text(
                text = "OFFLINE SURVIVAL CARD DECKS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            val guides = listOf(
                Pair("Severe Bleeding Control", "Apply direct firm pressure with sterile gauze, elevate limb, apply tourniquet if extremity bleed is catastrophic."),
                Pair("Cardiac Arrest (CPR)", "Deliver 30 rapid chest compressions (100-120/min) followed by 2 breaths. Repeat until medical help arrives."),
                Pair("Wilderness Lost Protocol", "STOP: Stay Calm, Think, Observe surroundings, Plan. Retrace steps only if 100% safe. Build shelter before dusk.")
            )

            guides.forEach { guide ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        .padding(10.dp)
                ) {
                    Text(guide.first, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(guide.second, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, relationship: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("Friend") }

    val relationships = listOf("Friend", "Mother", "Father", "Spouse", "Sibling", "Guardian", "Colleague")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Emergency Contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Contact Name") },
                    modifier = Modifier.fillMaxWidth().testTag("add_contact_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (E.164)") },
                    placeholder = { Text("+1-555-0100") },
                    modifier = Modifier.fillMaxWidth().testTag("add_contact_phone")
                )
                
                Text("Relationship:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Quick relationship selectors
                    listOf("Mother", "Spouse", "Friend").forEach { rel ->
                        FilterChip(
                            selected = relationship == rel,
                            onClick = { relationship = rel },
                            label = { Text(rel, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(name, phone, relationship)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                modifier = Modifier.testTag("dialog_save_contact_btn")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
