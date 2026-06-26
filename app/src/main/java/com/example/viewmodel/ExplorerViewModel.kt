package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExplorerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExplorerRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExplorerRepository(database)

        // Seed initial data on startup
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedInitialData()
        }
    }

    // Flows from repository
    val isOnline = repository.isOnline
    val activeRegionId = repository.activeRegionId
    val isHelperModeEnabled = repository.isHelperModeEnabled
    val helperRadius = repository.helperRadius
    val contacts = repository.allContacts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val regions = repository.allRegions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sosEvents = repository.allSOSEvents.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    private val _allPlaces = repository.allPlaces.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state states
    val selectedCategory = MutableStateFlow("Food")
    val searchQuery = MutableStateFlow("")
    val activePOI = MutableStateFlow<SavedPlace?>(null)

    // Filtered Places based on active city, selected category, and search query
    val filteredPlaces: StateFlow<List<SavedPlace>> = combine(
        _allPlaces,
        activeRegionId,
        selectedCategory,
        searchQuery
    ) { all, cityId, category, query ->
        all.filter { place ->
            val matchesCity = when (cityId) {
                "bangalore" -> place.id.startsWith("b_")
                "paris" -> place.id.startsWith("p_")
                "tokyo" -> place.id.startsWith("t_")
                "london" -> place.id.startsWith("l_")
                "new_york" -> place.id.startsWith("n_")
                else -> true
            }
            val matchesCategory = place.category.equals(category, ignoreCase = true)
            val matchesSearch = query.isEmpty() || place.name.contains(query, ignoreCase = true) || 
                                place.subcategory.contains(query, ignoreCase = true) ||
                                place.description.contains(query, ignoreCase = true)
            
            matchesCity && matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active SOS event
    private val _activeSOS = MutableStateFlow<SOSEvent?>(null)
    val activeSOS: StateFlow<SOSEvent?> = _activeSOS

    // Active Safety Check-In Timer State
    private val _safetyTimerSecondsLeft = MutableStateFlow<Int?>(null)
    val safetyTimerSecondsLeft: StateFlow<Int?> = _safetyTimerSecondsLeft
    private var timerJob: Job? = null

    // Real-time map viewport center (simulated based on selected city)
    private val _mapLat = MutableStateFlow(12.9716)
    val mapLat: StateFlow<Double> = _mapLat

    private val _mapLng = MutableStateFlow(77.5946)
    val mapLng: StateFlow<Double> = _mapLng

    // Live AI Chat State
    val aiResponse = MutableStateFlow<String?>(null)
    val isAiLoading = MutableStateFlow(false)

    // Nearby simulated alerts if you are an active helper
    private val _incomingHelperAlert = MutableStateFlow<HelperNotification?>(null)
    val incomingHelperAlert: StateFlow<HelperNotification?> = _incomingHelperAlert

    init {
        // Sync map lat/lng when city changes
        viewModelScope.launch {
            activeRegionId.collect { cityId ->
                val coords = getCityCoordinates(cityId)
                _mapLat.value = coords.first
                _mapLng.value = coords.second
            }
        }

        // Monitor active SOS on DB
        viewModelScope.launch {
            repository.allSOSEvents.collect { list ->
                val active = list.firstOrNull { it.status == "ACTIVE" }
                _activeSOS.value = active
            }
        }

        // Periodically trigger a simulated helper alert if Helper Mode is enabled
        viewModelScope.launch {
            while (true) {
                delay(20000) // check every 20 seconds
                if (isHelperModeEnabled.value && _activeSOS.value == null && _incomingHelperAlert.value == null) {
                    // Trigger a nearby emergency simulation!
                    val distance = (300..1800).random()
                    val direction = listOf("north-east", "south-west", "north", "west", "south").random()
                    _incomingHelperAlert.value = HelperNotification(
                        id = "helper_alert_${System.currentTimeMillis()}",
                        victimName = listOf("Alex S.", "Jessica T.", "Dev K.").random(),
                        message = listOf("Car stranded on roadside", "Sprained ankle on hiking trail", "Lost in dense alleyways").random(),
                        distance = "~${distance}m $direction",
                        battery = (15..55).random(),
                        lat = _mapLat.value + (2000..9000).random() / 1000000.0 * if (listOf(true, false).random()) 1 else -1,
                        lng = _mapLng.value + (2000..9000).random() / 1000000.0 * if (listOf(true, false).random()) 1 else -1
                    )
                }
            }
        }
    }

    private fun getCityCoordinates(cityId: String): Pair<Double, Double> {
        return when (cityId) {
            "bangalore" -> Pair(12.9716, 77.5946)
            "paris" -> Pair(48.8566, 2.3522)
            "tokyo" -> Pair(35.6762, 139.6503)
            "london" -> Pair(51.5074, -0.1278)
            "new_york" -> Pair(40.7128, -74.0060)
            else -> Pair(12.9716, 77.5946)
        }
    }

    // Toggle Online/Offline
    fun toggleOnline() {
        repository.setOnlineStatus(!isOnline.value)
    }

    fun selectCity(cityId: String) {
        repository.setActiveRegion(cityId)
    }

    fun setHelperModeEnabled(enabled: Boolean) {
        repository.setHelperMode(enabled)
        if (!enabled) {
            _incomingHelperAlert.value = null
        }
    }

    fun setHelperRadius(meters: Int) {
        repository.setHelperRadius(meters)
    }

    // Add Emergency Contact
    fun addContact(name: String, phone: String, relationship: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val contact = EmergencyContact(
                name = name,
                phone = phone,
                relationship = relationship,
                isVerified = true
            )
            repository.insertContact(contact)
        }
    }

    // Delete Emergency Contact
    fun removeContact(contact: EmergencyContact) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteContact(contact)
        }
    }

    // Trigger SOS
    fun triggerSOS(customMessage: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Cancel any active safety timer since SOS is now triggered
            cancelSafetyTimer()

            val active = repository.getActiveSOS()
            if (active != null) return@launch

            val newSOS = SOSEvent(
                id = "sos_${System.currentTimeMillis()}",
                timestamp = System.currentTimeMillis(),
                lat = _mapLat.value,
                lng = _mapLng.value,
                message = customMessage.ifBlank { "Emergency! Need immediate assistance." },
                status = "ACTIVE"
            )
            repository.insertSOS(newSOS)
        }
    }

    // Cancel Active SOS
    fun cancelSOS() {
        viewModelScope.launch(Dispatchers.IO) {
            val active = _activeSOS.value ?: return@launch
            repository.updateSOSStatus(active.id, "CANCELLED")
            _activeSOS.value = null
        }
    }

    // Resolve SOS
    fun resolveSOS() {
        viewModelScope.launch(Dispatchers.IO) {
            val active = _activeSOS.value ?: return@launch
            repository.updateSOSStatus(active.id, "RESOLVED")
            _activeSOS.value = null
        }
    }

    // Safety Timer
    fun startSafetyTimer(seconds: Int) {
        timerJob?.cancel()
        _safetyTimerSecondsLeft.value = seconds
        repository.setSafetyTimer(seconds.toLong())

        timerJob = viewModelScope.launch {
            while ((_safetyTimerSecondsLeft.value ?: 0) > 0) {
                delay(1000)
                val current = _safetyTimerSecondsLeft.value ?: 0
                _safetyTimerSecondsLeft.value = current - 1
                repository.setSafetyTimer((current - 1).toLong())
            }
            // Timer expired! Trigger Auto-SOS
            triggerSOS("Safety Check-In expired. Automated SOS triggered.")
            _safetyTimerSecondsLeft.value = null
            repository.setSafetyTimer(null)
        }
    }

    fun cancelSafetyTimer() {
        timerJob?.cancel()
        _safetyTimerSecondsLeft.value = null
        repository.setSafetyTimer(null)
    }

    // Region Download trigger
    fun downloadRegion(regionId: String) {
        repository.simulateDownloadRegion(regionId, viewModelScope)
    }

    // Accept Incoming Helper Request
    fun acceptHelperRequest() {
        val alert = _incomingHelperAlert.value ?: return
        viewModelScope.launch {
            _incomingHelperAlert.value = alert.copy(isAccepted = true)
            delay(10000) // simulation: victim gets helper confirmation
        }
    }

    fun dismissHelperRequest() {
        _incomingHelperAlert.value = null
    }

    // AI travel assistance queries
    fun askAI(query: String) {
        val currentCityName = when (activeRegionId.value) {
            "bangalore" -> "Bangalore, India"
            "paris" -> "Paris, France"
            "tokyo" -> "Tokyo, Japan"
            "london" -> "London, United Kingdom"
            "new_york" -> "New York, USA"
            else -> "my current location"
        }

        val prompt = """
            You are Explorer's Smart AI Travel Guide. 
            The user is currently exploring $currentCityName.
            They are asking: "$query"
            
            Provide a helpful, precise, local response. Highlight 2-3 specific places, cultural etiquette tips, or safety recommendations matching their request. Keep it engaging but professional, and keep the response under 180 words.
        """.trimIndent()

        viewModelScope.launch {
            isAiLoading.value = true
            aiResponse.value = null
            val result = GeminiClient.generateTravelTips(prompt)
            aiResponse.value = result
            isAiLoading.value = false
        }
    }

    fun clearAiResponse() {
        aiResponse.value = null
    }

    // GDPR Operations
    fun exportUserData(onDone: (String) -> Unit) {
        viewModelScope.launch {
            val contactsCount = contacts.value.size
            val sosCount = sosEvents.value.size
            val data = """
                {
                  "app": "Explorer Travel Companion",
                  "exported_at": "${java.time.Instant.now()}",
                  "user_profile": {
                    "locale": "en-US",
                    "helper_mode_enabled": ${isHelperModeEnabled.value},
                    "helper_radius_meters": ${helperRadius.value}
                  },
                  "emergency_contacts": [
                    ${contacts.value.joinToString(",") { "{\"name\":\"${it.name}\",\"phone\":\"${it.phone}\",\"relation\":\"${it.relationship}\"}" }}
                  ],
                  "sos_history_count": $sosCount
                }
            """.trimIndent()
            delay(1000) // simulated generation speed
            onDone(data)
        }
    }

    fun deleteUserData(onDone: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Delete contacts
            contacts.value.forEach {
                repository.deleteContact(it)
            }
            // Reset state
            setHelperModeEnabled(false)
            setHelperRadius(2000)
            cancelSafetyTimer()
            cancelSOS()
            delay(1000)
            onDone()
        }
    }
}

// Simple helper class for Incoming active alerts
data class HelperNotification(
    val id: String,
    val victimName: String,
    val message: String,
    val distance: String,
    val battery: Int,
    val lat: Double,
    val lng: Double,
    val isAccepted: Boolean = false
)
