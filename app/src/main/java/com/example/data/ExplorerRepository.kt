package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ExplorerRepository(private val db: AppDatabase) {

    val allContacts: Flow<List<EmergencyContact>> = db.contactDao().getAllContacts()
    val allRegions: Flow<List<OfflineRegion>> = db.regionDao().getAllRegions()
    val allSOSEvents: Flow<List<SOSEvent>> = db.sosDao().getAllSOSEvents()
    val allPlaces: Flow<List<SavedPlace>> = db.placeDao().getAllPlaces()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline

    private val _activeRegionId = MutableStateFlow("bangalore")
    val activeRegionId: StateFlow<String> = _activeRegionId

    // Helper settings
    private val _isHelperModeEnabled = MutableStateFlow(false)
    val isHelperModeEnabled: StateFlow<Boolean> = _isHelperModeEnabled

    private val _helperRadius = MutableStateFlow(2000) // meters
    val helperRadius: StateFlow<Int> = _helperRadius

    // Active simulated safety timer
    private val _safetyTimerDuration = MutableStateFlow<Long?>(null) // in seconds, null if not set
    val safetyTimerDuration: StateFlow<Long?> = _safetyTimerDuration

    fun setOnlineStatus(online: Boolean) {
        _isOnline.value = online
    }

    fun setActiveRegion(regionId: String) {
        _activeRegionId.value = regionId
    }

    fun setHelperMode(enabled: Boolean) {
        _isHelperModeEnabled.value = enabled
    }

    fun setHelperRadius(radius: Int) {
        _helperRadius.value = radius
    }

    fun setSafetyTimer(seconds: Long?) {
        _safetyTimerDuration.value = seconds
    }

    // Contact Operations
    suspend fun insertContact(contact: EmergencyContact) = db.contactDao().insertContact(contact)
    suspend fun deleteContact(contact: EmergencyContact) = db.contactDao().deleteContact(contact)
    suspend fun getContactCount(): Int = db.contactDao().getContactCount()

    // Region Operations
    suspend fun insertRegion(region: OfflineRegion) = db.regionDao().insertRegion(region)

    // SOS Operations
    suspend fun insertSOS(event: SOSEvent) = db.sosDao().insertSOS(event)
    suspend fun updateSOSStatus(id: String, status: String) = db.sosDao().updateSOSStatus(id, status)
    suspend fun getActiveSOS(): SOSEvent? = db.sosDao().getActiveSOS()

    // Place Operations
    suspend fun insertPlace(place: SavedPlace) = db.placeDao().insertPlace(place)
    suspend fun deletePlaceById(id: String) = db.placeDao().deletePlaceById(id)
    suspend fun getPlaceById(id: String): SavedPlace? = db.placeDao().getPlaceById(id)
    fun getPlacesByCategory(category: String): Flow<List<SavedPlace>> = db.placeDao().getPlacesByCategory(category)

    // Initial setup to seed data
    suspend fun seedInitialData() {
        // Seed some default regions
        if (db.regionDao().getRegionById("bangalore") == null) {
            db.regionDao().insertRegion(OfflineRegion("bangalore", "Bangalore (Default)", "2.4 MB", 120, "Complete", 1.0f))
            db.regionDao().insertRegion(OfflineRegion("paris", "Paris", "12.8 MB", 450, "Not Downloaded", 0.0f))
            db.regionDao().insertRegion(OfflineRegion("tokyo", "Tokyo", "24.5 MB", 980, "Not Downloaded", 0.0f))
            db.regionDao().insertRegion(OfflineRegion("london", "London", "18.2 MB", 670, "Not Downloaded", 0.0f))
            db.regionDao().insertRegion(OfflineRegion("new_york", "New York", "31.1 MB", 1250, "Not Downloaded", 0.0f))

            // Seed default Bangalore POIs (since it's pre-downloaded)
            seedCityPOIs("bangalore")
        }

        // Seed default emergency contacts if empty
        if (db.contactDao().getContactCount() == 0) {
            db.contactDao().insertContact(EmergencyContact(name = "Mom", phone = "+1-555-0100", relationship = "Mother", isVerified = true))
            db.contactDao().insertContact(EmergencyContact(name = "John Friend", phone = "+1-555-0188", relationship = "Friend", isVerified = true))
        }
    }

    // Seed POIs depending on the city/region
    suspend fun seedCityPOIs(cityId: String) {
        when (cityId) {
            "bangalore" -> {
                insertPlace(SavedPlace("b_spice", "Spice Garden", "Food", "Indian & Vegetarian", 4.3, 2, 12.9716, 77.5946, "MG Road, Bangalore", "+91 80 1234 5678", "Famous for its authentic North and South Indian vegetarian delicacies, stylish decor, and cozy family-friendly garden seating.", openHours = "08:00 - 22:30", isSavedOffline = true))
                insertPlace(SavedPlace("b_temple", "Senso Palace", "Food", "Asian Fusion", 4.5, 3, 12.9740, 77.5960, "Indiranagar, Bangalore", "+91 80 4321 8765", "A stunning upscale Japanese dining experience serving delicious sushi rolls, ramen bowls, and matcha drinks.", openHours = "12:00 - 23:00", isSavedOffline = true))
                insertPlace(SavedPlace("b_palace", "Bangalore Palace", "Tourist", "Landmark & Historical", 4.6, 2, 12.9982, 77.5920, "Vasanth Nagar, Bangalore", "+91 80 2235 5555", "A magnificent royal palace built in Tudor Revival style architecture, completed in 1944. Features elegant carvings and historic relics.", openHours = "10:00 - 17:30", isSavedOffline = true))
                insertPlace(SavedPlace("b_gardens", "Lalbagh Botanical Garden", "Tourist", "Nature & Recreation", 4.7, 1, 12.9426, 77.5906, "Mavalli, Bangalore", "+91 80 2657 1925", "An ancient botanical garden originally commissioned by Hyder Ali. Highlights include the beautiful Glass House and over 1,000 species of flora.", openHours = "06:00 - 19:00", isSavedOffline = true))
                insertPlace(SavedPlace("b_stay1", "Backpacker's Den Bangalore", "Stay", "Hostel", 4.1, 1, 12.9690, 77.5900, "Koramangala, Bangalore", "+91 80 9876 5432", "A lively, pocket-friendly backpacker's hostel featuring free fast Wi-Fi, a clean shared kitchen, individual lockers, and air conditioning.", openHours = "24 Hours", isSavedOffline = true))
                insertPlace(SavedPlace("b_stay2", "The Elanza Hotel", "Stay", "Hotel", 4.4, 3, 12.9602, 77.5990, "Richmond Road, Bangalore", "+91 80 2223 3555", "A premium boutique hotel featuring contemporary design rooms, dynamic business centers, and outstanding multi-cuisine room dining.", openHours = "24 Hours", isSavedOffline = true))
            }
            "paris" -> {
                insertPlace(SavedPlace("p_bistro", "Le Bistrot Gourmand", "Food", "French Cuisine", 4.6, 3, 48.8566, 2.3522, "Rue Saint-Denis, Paris", "+33 1 45 67 89", "Charming neighborhood bistro with classic French dishes like Escargots, Coq au Vin, and perfectly caramelized Crème Brûlée.", openHours = "11:30 - 22:30", isSavedOffline = true))
                insertPlace(SavedPlace("p_tower", "Eiffel Tower", "Tourist", "Landmark", 4.8, 3, 48.8584, 2.2945, "Champ de Mars, Paris", "+33 8 92 70 12", "The world-famous wrought-iron lattice tower on the Champ de Mars, designed by Gustave Eiffel. Breathtaking city vistas from the observation deck.", openHours = "09:30 - 23:45", isSavedOffline = true))
                insertPlace(SavedPlace("p_louvre", "Louvre Museum", "Tourist", "Cultural", 4.7, 2, 48.8606, 2.3376, "Rue de Rivoli, Paris", "+33 1 40 20 50", "The world's largest art museum, housed in the historic Louvre Palace. Home to the Mona Lisa, Venus de Milo, and priceless archaeological artifacts.", openHours = "09:00 - 18:00", isSavedOffline = true))
                insertPlace(SavedPlace("p_hostel", "Les Piaules Nation", "Stay", "Hostel", 4.2, 1, 48.8480, 2.3950, "Boulevard de Charonne, Paris", "+33 1 43 55 06", "A modern design hostel featuring custom wooden pod beds, private lockers, a rooftop bar with view of Paris, and helpful English-speaking staff.", openHours = "24 Hours", isSavedOffline = true))
            }
            "tokyo" -> {
                insertPlace(SavedPlace("t_sushi", "Sushi Zen Shibuya", "Food", "Sushi & Teppanyaki", 4.8, 4, 35.6580, 139.7016, "Shibuya, Tokyo", "+81 3 1234 5678", "Exquisite Edomae sushi crafted by master chefs using seafood flown in daily from Toyosu Market. Highly recommended counter seat experience.", openHours = "12:00 - 22:00", isSavedOffline = true))
                insertPlace(SavedPlace("t_temple", "Senso-ji Temple", "Tourist", "Landmark & Temple", 4.7, 1, 35.7148, 139.7967, "Asakusa, Tokyo", "+81 3 3842 0181", "Tokyo's oldest and most iconic Buddhist temple, dedicated to Kannon Bodhisattva. Features the towering Kaminarimon gate and shopping street.", openHours = "06:00 - 17:00", isSavedOffline = true))
                insertPlace(SavedPlace("t_crossing", "Shibuya Crossing", "Tourist", "Hidden Gem & Photo Spot", 4.6, 1, 35.6595, 139.7005, "Shibuya Crossing, Tokyo", "N/A", "The world's busiest pedestrian scramble intersection. Experience the energetic rhythm of Tokyo as hundreds cross in perfect harmony.", openHours = "24 Hours", isSavedOffline = true))
                insertPlace(SavedPlace("t_hostel", "Nui. Hostel & Bar Lounge", "Stay", "Hostel", 4.5, 2, 35.7042, 139.7915, "Kuramae, Tokyo", "+81 3 6240 9853", "A gorgeous stylish hostel built from a converted toy warehouse, combining industrial chic wood designs with a cozy craft beer cafe lounge.", openHours = "24 Hours", isSavedOffline = true))
            }
            "london" -> {
                insertPlace(SavedPlace("l_pub", "The Windsor Castle Pub", "Food", "British Pub", 4.4, 2, 51.5074, -0.1278, "Campden Hill Rd, London", "+44 20 7243 0123", "A charming historic pub with oak paneling, hidden garden terraces, outstanding cask ales, and authentic Sunday Roast dinners.", openHours = "11:00 - 23:00", isSavedOffline = true))
                insertPlace(SavedPlace("l_ben", "Big Ben & Westminster", "Tourist", "Landmark", 4.7, 1, 51.5007, -0.1246, "Westminster, London", "N/A", "The iconic Elizabeth Tower houses Great Bell 'Big Ben', part of the stunning Palace of Westminster along the River Thames.", openHours = "24 Hours", isSavedOffline = true))
                insertPlace(SavedPlace("l_eye", "The London Eye", "Tourist", "Recreation", 4.5, 3, 51.5033, -0.1195, "Lambeth, London", "+44 87 1781 3000", "The world's tallest cantilevered observation wheel, offering magnificent 360-degree views across London's skyline.", openHours = "10:00 - 20:30", isSavedOffline = true))
                insertPlace(SavedPlace("l_hotel", "CitizenM Tower of London", "Stay", "Hotel", 4.6, 3, 51.5090, -0.0760, "Trinity Square, London", "+44 20 3519 1111", "Premium tech-savvy boutique hotel featuring iPad controlled ambient mood lightning, giant wall-to-wall comfortable beds, and panoramic views.", openHours = "24 Hours", isSavedOffline = true))
            }
            "new_york" -> {
                insertPlace(SavedPlace("n_deli", "Katz's Delicatessen", "Food", "NY Deli", 4.5, 2, 40.7222, -73.9874, "East Houston St, New York", "+1 212-254-2246", "A legendary, bustling no-frills kosher-style deli established in 1888, serving world-famous hand-carved pastrami sandwiches.", openHours = "08:00 - 22:45", isSavedOffline = true))
                insertPlace(SavedPlace("n_park", "Central Park", "Tourist", "Nature & Park", 4.8, 1, 40.7851, -73.9682, "Manhattan, New York", "N/A", "An expansive 843-acre urban oasis in the heart of Manhattan, featuring scenic lakes, walking paths, castles, and theatrical lawns.", openHours = "06:00 - 01:00", isSavedOffline = true))
                insertPlace(SavedPlace("n_broadway", "Broadway Theatre District", "Tourist", "Cultural", 4.7, 4, 40.7590, -73.9845, "Times Square, New York", "N/A", "The epicenter of American theatre, featuring world-class musical performances and historical theatres surrounded by dazzling billboards.", openHours = "10:00 - 23:00", isSavedOffline = true))
                insertPlace(SavedPlace("n_hostel", "The Local NY", "Stay", "Hostel", 4.3, 2, 40.7485, -73.9482, "Long Island City, New York", "+1 347-738-5251", "A highly rated boutique hostel with high ceilings, large windows, custom bunk beds, an on-site craft beer bar, and skyline views.", openHours = "24 Hours", isSavedOffline = true))
            }
        }
    }

    // Download region simulation
    fun simulateDownloadRegion(regionId: String, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            val region = db.regionDao().getRegionById(regionId) ?: return@launch
            if (region.status == "Complete") return@launch

            // Set to downloading
            db.regionDao().insertRegion(region.copy(status = "Downloading", progress = 0.0f))

            // Update progress in steps
            for (i in 1..10) {
                delay(400) // delay to show downloading animation
                val progress = i / 10.0f
                db.regionDao().updateDownloadStatus(regionId, "Downloading", progress)
            }

            // Populates POIs in DB
            seedCityPOIs(regionId)

            // Complete!
            db.regionDao().updateDownloadStatus(regionId, "Complete", 1.0f)
        }
    }
}
