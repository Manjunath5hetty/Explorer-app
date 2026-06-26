package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val relationship: String,
    val isVerified: Boolean = true
)

@Entity(tableName = "offline_regions")
data class OfflineRegion(
    @PrimaryKey val id: String,
    val name: String,
    val size: String,
    val tileCount: Int,
    val status: String, // "Not Downloaded", "Downloading", "Complete"
    val progress: Float = 0.0f
)

@Entity(tableName = "sos_events")
data class SOSEvent(
    @PrimaryKey val id: String,
    val timestamp: Long,
    val lat: Double,
    val lng: Double,
    val message: String,
    val status: String, // "ACTIVE", "RESOLVED", "CANCELLED"
    val contactsNotified: Int = 3,
    val helpersAlerted: Int = 7
)

@Entity(tableName = "saved_places")
data class SavedPlace(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "Food", "Tourist", "Stay"
    val subcategory: String, // "Indian", "Hidden Gem", "Hostel", etc.
    val rating: Double,
    val priceLevel: Int, // 1 to 4
    val lat: Double,
    val lng: Double,
    val address: String,
    val phone: String,
    val description: String,
    val openHours: String = "08:00 - 22:00",
    val isSavedOffline: Boolean = false
)
