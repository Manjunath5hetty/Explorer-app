package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<EmergencyContact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContact)

    @Delete
    suspend fun deleteContact(contact: EmergencyContact)

    @Query("SELECT COUNT(*) FROM emergency_contacts")
    suspend fun getContactCount(): Int
}

@Dao
interface RegionDao {
    @Query("SELECT * FROM offline_regions ORDER BY name ASC")
    fun getAllRegions(): Flow<List<OfflineRegion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegion(region: OfflineRegion)

    @Query("UPDATE offline_regions SET status = :status, progress = :progress WHERE id = :id")
    suspend fun updateDownloadStatus(id: String, status: String, progress: Float)

    @Query("SELECT * FROM offline_regions WHERE id = :id")
    suspend fun getRegionById(id: String): OfflineRegion?
}

@Dao
interface SOSDao {
    @Query("SELECT * FROM sos_events ORDER BY timestamp DESC")
    fun getAllSOSEvents(): Flow<List<SOSEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSOS(event: SOSEvent)

    @Query("UPDATE sos_events SET status = :status WHERE id = :id")
    suspend fun updateSOSStatus(id: String, status: String)

    @Query("SELECT * FROM sos_events WHERE status = 'ACTIVE' LIMIT 1")
    suspend fun getActiveSOS(): SOSEvent?
}

@Dao
interface PlaceDao {
    @Query("SELECT * FROM saved_places ORDER BY name ASC")
    fun getAllPlaces(): Flow<List<SavedPlace>>

    @Query("SELECT * FROM saved_places WHERE category = :category ORDER BY rating DESC")
    fun getPlacesByCategory(category: String): Flow<List<SavedPlace>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlace(place: SavedPlace)

    @Query("DELETE FROM saved_places WHERE id = :id")
    suspend fun deletePlaceById(id: String)

    @Query("SELECT * FROM saved_places WHERE id = :id")
    suspend fun getPlaceById(id: String): SavedPlace?
}

@Database(
    entities = [
        EmergencyContact::class,
        OfflineRegion::class,
        SOSEvent::class,
        SavedPlace::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun regionDao(): RegionDao
    abstract fun sosDao(): SOSDao
    abstract fun placeDao(): PlaceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "explorer_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
