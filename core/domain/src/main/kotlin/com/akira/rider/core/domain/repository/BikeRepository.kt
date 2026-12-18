package com.akira.rider.core.domain.repository

import com.akira.rider.core.data.model.BikeProfile
import com.akira.rider.core.data.model.BikeTelemetry
import com.akira.rider.core.data.model.ConnectionState
import kotlinx.coroutines.flow.Flow

interface BikeRepository {
    // Profile management
    fun observeBikeProfile(bikeId: String): Flow<BikeProfile?>
    fun observeConnectedBike(): Flow<BikeProfile?>
    fun getAllBikes(): Flow<List<BikeProfile>>
    suspend fun saveBikeProfile(profile: BikeProfile)
    suspend fun deleteBikeProfile(bikeId: String)
    suspend fun updateConnectionState(bikeId: String, isConnected: Boolean)

    // Telemetry
    fun observeLatestTelemetry(bikeId: String): Flow<BikeTelemetry?>
    fun observeTelemetryHistory(bikeId: String, limit: Int): Flow<List<BikeTelemetry>>
    fun observeTelemetryRange(bikeId: String, startTime: Long, endTime: Long): Flow<List<BikeTelemetry>>
    suspend fun saveTelemetry(telemetry: BikeTelemetry)
    suspend fun saveTelemetryBatch(telemetryList: List<BikeTelemetry>)
    suspend fun cleanupOldTelemetry(bikeId: String, olderThan: Long)

    // Connection state
    fun observeConnectionState(): Flow<ConnectionState>
    suspend fun updateConnectionState(state: ConnectionState)
}