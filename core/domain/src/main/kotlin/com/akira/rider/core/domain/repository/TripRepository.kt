package com.akira.rider.core.domain.repository

import com.akira.rider.core.data.model.Trip
import com.akira.rider.core.data.model.TripSummary
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrip(tripId: String): Flow<Trip?>
    fun observeTripsByBike(bikeId: String): Flow<List<Trip>>
    fun observeUnsyncedTrips(): Flow<List<Trip>>
    fun observeTripsPaged(bikeId: String, limit: Int, offset: Int): Flow<List<Trip>>
    fun observeTripSummaries(bikeId: String, limit: Int): Flow<List<TripSummary>>

    suspend fun getTripCount(bikeId: String): Int
    suspend fun getTotalDistance(bikeId: String): Float
    suspend fun getTotalDuration(bikeId: String): Long
    suspend fun getMaxSpeedEver(bikeId: String): Float

    suspend fun saveTrip(trip: Trip)
    suspend fun saveTrips(trips: List<Trip>)
    suspend fun updateTrip(trip: Trip)
    suspend fun markTripSynced(tripId: String)
    suspend fun deleteTrip(tripId: String)
}