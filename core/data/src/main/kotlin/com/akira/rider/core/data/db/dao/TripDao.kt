package com.akira.rider.core.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.akira.rider.core.data.model.TripEntity
import com.akira.rider.core.data.model.TripWaypointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Query("SELECT * FROM trips WHERE id = :id")
    fun getTrip(id: String): Flow<TripEntity?>

    @Query("SELECT * FROM trips WHERE bikeId = :bikeId ORDER BY startTime DESC")
    fun getTripsByBike(bikeId: String): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE isSynced = 0 ORDER BY startTime ASC")
    fun getUnsyncedTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips ORDER BY startTime DESC LIMIT :limit OFFSET :offset")
    fun getTripsPaged(limit: Int, offset: Int): Flow<List<TripEntity>>

    @Query("SELECT COUNT(*) FROM trips WHERE bikeId = :bikeId")
    suspend fun getTripCount(bikeId: String): Int

    @Query("SELECT SUM(distanceMeters) FROM trips WHERE bikeId = :bikeId")
    suspend fun getTotalDistance(bikeId: String): Float?

    @Query("SELECT SUM(durationSeconds) FROM trips WHERE bikeId = :bikeId")
    suspend fun getTotalDuration(bikeId: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrips(trips: List<TripEntity>): List<Long>

    @Update
    suspend fun updateTrip(trip: TripEntity): Int

    @Query("UPDATE trips SET isSynced = 1, syncedAt = :time, updatedAt = :time WHERE id = :id")
    suspend fun markTripSynced(id: String, time: Long): Int

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun deleteTrip(id: String): Int

    // Waypoints
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWaypoints(waypoints: List<TripWaypointEntity>): List<Long>

    @Query("SELECT * FROM trip_waypoints WHERE tripId = :tripId ORDER BY sequence ASC")
    fun getWaypoints(tripId: String): Flow<List<TripWaypointEntity>>

    @Query("DELETE FROM trip_waypoints WHERE tripId = :tripId")
    suspend fun deleteWaypoints(tripId: String): Int

    // Summary queries for dashboard
    @Query("""
        SELECT id, name, startTime, distanceMeters/1000.0 as distanceKm,
               durationSeconds/60 as durationMinutes, averageSpeedKmh, maxSpeedKmh, navigationProvider
        FROM trips
        WHERE bikeId = :bikeId
        ORDER BY startTime DESC
        LIMIT :limit
    """)
    fun getTripSummaries(bikeId: String, limit: Int): Flow<List<TripSummaryEntity>>

    @Query("SELECT MAX(maxSpeedKmh) FROM trips WHERE bikeId = :bikeId")
    suspend fun getMaxSpeedEver(bikeId: String): Float?
}

data class TripSummaryEntity(
    val id: String,
    val name: String,
    val startTime: Long,
    val distanceKm: Float,
    val durationMinutes: Long,
    val averageSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val navigationProvider: String?
)