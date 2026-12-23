package com.company.employeetracker.data.local

import androidx.room.*

@Entity(tableName = "pending_locations")
data class PendingLocationEntity(
    @PrimaryKey val clientPointId: String,
    val sessionId: Int?,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float?,
    val speed: Float?,
    val bearing: Float?,
    val altitude: Double?,
    val batteryPct: Int?,
    val connectivityStatus: String,
    val permissionStatus: String,
    val recordedAtIso: String
)

@Dao
interface LocationDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(point: PendingLocationEntity)

    @Query("SELECT * FROM pending_locations ORDER BY recordedAtIso ASC LIMIT :limit")
    suspend fun getPending(limit: Int = 50): List<PendingLocationEntity>

    @Query("DELETE FROM pending_locations WHERE clientPointId IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}

@Database(entities = [PendingLocationEntity::class], version = 1, exportSchema = false)
abstract class TrackerDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
}
