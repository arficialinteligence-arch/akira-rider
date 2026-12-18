package com.akira.rider.core.data.repository

import com.akira.rider.core.data.db.AppDatabase
import com.akira.rider.core.data.model.BikeProfile
import com.akira.rider.core.data.model.BikeProfileEntity
import com.akira.rider.core.data.model.BikeTelemetry
import com.akira.rider.core.data.model.BikeTelemetryEntity
import com.akira.rider.core.data.model.ConnectionState
import com.akira.rider.core.domain.repository.BikeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BikeRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : BikeRepository {

    private val bikeDao = database.bikeDao()

    override fun observeBikeProfile(bikeId: String): Flow<BikeProfile?> =
        bikeDao.getBikeProfile(bikeId)
            .map { it?.let { BikeProfile.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeConnectedBike(): Flow<BikeProfile?> =
        bikeDao.getConnectedBike()
            .map { it?.let { BikeProfile.fromEntity(it) } }
            .distinctUntilChanged()

    override fun getAllBikes(): Flow<List<BikeProfile>> =
        bikeDao.getAllBikes()
            .map { it.map { BikeProfile.fromEntity(it) } }
            .distinctUntilChanged()

    override suspend fun saveBikeProfile(profile: BikeProfile) {
        bikeDao.insertBikeProfile(profile.toEntity())
    }

    override suspend fun deleteBikeProfile(bikeId: String) {
        bikeDao.deleteBikeProfile(bikeId)
    }

    override suspend fun updateConnectionState(bikeId: String, isConnected: Boolean) {
        bikeDao.updateConnectionState(bikeId, isConnected, System.currentTimeMillis())
    }

    // Telemetry
    override fun observeLatestTelemetry(bikeId: String): Flow<BikeTelemetry?> =
        bikeDao.getLatestTelemetry(bikeId)
            .map { it?.let { BikeTelemetry.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeTelemetryHistory(bikeId: String, limit: Int): Flow<List<BikeTelemetry>> =
        bikeDao.getRecentTelemetry(bikeId, limit)
            .map { it.map { BikeTelemetry.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeTelemetryRange(bikeId: String, startTime: Long, endTime: Long): Flow<List<BikeTelemetry>> =
        bikeDao.getTelemetryRange(bikeId, startTime, endTime)
            .map { it.map { BikeTelemetry.fromEntity(it) } }
            .distinctUntilChanged()

    override suspend fun saveTelemetry(telemetry: BikeTelemetry) {
        bikeDao.insertTelemetry(telemetry.toEntity())
    }

    override suspend fun saveTelemetryBatch(telemetryList: List<BikeTelemetry>) {
        bikeDao.insertTelemetryBatch(telemetryList.map { it.toEntity() })
    }

    override suspend fun cleanupOldTelemetry(bikeId: String, olderThan: Long) {
        bikeDao.deleteOldTelemetry(bikeId, olderThan)
    }

    // Connection state - using a simple in-memory state for now
    // In a real implementation, this would be persisted or come from a service
    override fun observeConnectionState(): Flow<ConnectionState> {
        // This would typically come from a ConnectionStateManager service
        // For now, return a default state
        return kotlinx.coroutines.flow.flowOf(
            ConnectionState(
                isConnected = false,
                isConnecting = false,
                lastError = null,
                signalStrength = 0,
                reconnectAttempt = 0,
                nextReconnectIn = 0
            )
        )
    }

    override suspend fun updateConnectionState(state: ConnectionState) {
        // Implementation would update the connection state manager
    }
}