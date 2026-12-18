package com.akira.rider.core.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.akira.rider.core.data.model.BikeProfileEntity
import com.akira.rider.core.data.model.BikeTelemetryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BikeDao {
    @Query("SELECT * FROM bike_profiles WHERE id = :id")
    fun getBikeProfile(id: String): Flow<BikeProfileEntity?>

    @Query("SELECT * FROM bike_profiles WHERE isConnected = 1")
    fun getConnectedBike(): Flow<BikeProfileEntity?>

    @Query("SELECT * FROM bike_profiles ORDER BY updatedAt DESC")
    fun getAllBikes(): Flow<List<BikeProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBikeProfile(profile: BikeProfileEntity): Long

    @Update
    suspend fun updateBikeProfile(profile: BikeProfileEntity): Int

    @Query("UPDATE bike_profiles SET isConnected = :connected, lastConnectedAt = :time, updatedAt = :time WHERE id = :id")
    suspend fun updateConnectionState(id: String, connected: Boolean, time: Long): Int

    @Query("DELETE FROM bike_profiles WHERE id = :id")
    suspend fun deleteBikeProfile(id: String): Int

    // Telemetry
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTelemetry(telemetry: BikeTelemetryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTelemetryBatch(telemetryList: List<BikeTelemetryEntity>): List<Long>

    @Query("SELECT * FROM bike_telemetry WHERE bikeId = :bikeId ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTelemetry(bikeId: String, limit: Int): Flow<List<BikeTelemetryEntity>>

    @Query("SELECT * FROM bike_telemetry WHERE bikeId = :bikeId AND timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp ASC")
    fun getTelemetryRange(bikeId: String, startTime: Long, endTime: Long): Flow<List<BikeTelemetryEntity>>

    @Query("SELECT * FROM bike_telemetry WHERE bikeId = :bikeId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestTelemetry(bikeId: String): Flow<BikeTelemetryEntity?>

    @Query("DELETE FROM bike_telemetry WHERE bikeId = :bikeId AND timestamp < :cutoffTime")
    suspend fun deleteOldTelemetry(bikeId: String, cutoffTime: Long): Int

    @Query("SELECT COUNT(*) FROM bike_telemetry WHERE bikeId = :bikeId")
    suspend fun getTelemetryCount(bikeId: String): Int
}