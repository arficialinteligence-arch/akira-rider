package com.akira.rider.core.data.repository

import com.akira.rider.core.data.db.AppDatabase
import com.akira.rider.core.data.model.Trip
import com.akira.rider.core.data.model.TripEntity
import com.akira.rider.core.data.model.TripSummary
import com.akira.rider.core.data.model.TripSummaryEntity
import com.akira.rider.core.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : TripRepository {

    private val tripDao = database.tripDao()

    override fun observeTrip(tripId: String): Flow<Trip?> =
        tripDao.getTrip(tripId)
            .map { it?.let { Trip.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeTripsByBike(bikeId: String): Flow<List<Trip>> =
        tripDao.getTripsByBike(bikeId)
            .map { it.map { Trip.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeUnsyncedTrips(): Flow<List<Trip>> =
        tripDao.getUnsyncedTrips()
            .map { it.map { Trip.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeTripsPaged(bikeId: String, limit: Int, offset: Int): Flow<List<Trip>> =
        tripDao.getTripsPaged(limit, offset)
            .map { it.map { Trip.fromEntity(it) } }
            .distinctUntilChanged()

    override fun observeTripSummaries(bikeId: String, limit: Int): Flow<List<TripSummary>> =
        tripDao.getTripSummaries(bikeId, limit)
            .map { it.map { entity ->
                TripSummary(
                    id = entity.id,
                    name = entity.name,
                    startTime = entity.startTime,
                    distanceKm = entity.distanceKm,
                    durationMinutes = entity.durationMinutes,
                    averageSpeedKmh = entity.averageSpeedKmh,
                    maxSpeedKmh = entity.maxSpeedKmh,
                    navigationProvider = entity.navigationProvider?.let { com.akira.rider.core.data.model.NavigationProvider.valueOf(it.uppercase()) }
                )
            } }
            .distinctUntilChanged()

    override suspend fun getTripCount(bikeId: String): Int =
        tripDao.getTripCount(bikeId)

    override suspend fun getTotalDistance(bikeId: String): Float =
        tripDao.getTotalDistance(bikeId) ?: 0f

    override suspend fun getTotalDuration(bikeId: String): Long =
        tripDao.getTotalDuration(bikeId) ?: 0L

    override suspend fun getMaxSpeedEver(bikeId: String): Float =
        tripDao.getMaxSpeedEver(bikeId) ?: 0f

    override suspend fun saveTrip(trip: Trip) {
        tripDao.insertTrip(trip.toEntity())
    }

    override suspend fun saveTrips(trips: List<Trip>) {
        tripDao.insertTrips(trips.map { it.toEntity() })
    }

    override suspend fun updateTrip(trip: Trip) {
        tripDao.updateTrip(trip.toEntity())
    }

    override suspend fun markTripSynced(tripId: String) {
        tripDao.markTripSynced(tripId, System.currentTimeMillis())
    }

    override suspend fun deleteTrip(tripId: String) {
        tripDao.deleteTrip(tripId)
        tripDao.deleteWaypoints(tripId)
    }
}