package com.akira.rider.core.domain.usecase

import com.akira.rider.core.data.model.LatLng
import com.akira.rider.core.data.model.NavigationProvider
import com.akira.rider.core.data.model.TelemetrySnapshot
import com.akira.rider.core.data.model.Trip
import com.akira.rider.core.domain.repository.TripRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripTrackingUseCase @Inject constructor(
    private val tripRepository: TripRepository,
    private val scope: CoroutineScope
) {

    private val _isTracking = MutableStateFlow(false)
    val isTracking = _isTracking.asStateFlow().distinctUntilChanged()

    private val _currentTrip = MutableStateFlow<Trip?>(null)
    val currentTrip = _currentTrip.asStateFlow().distinctUntilChanged()

    private val _tripStats = MutableStateFlow<TripStats>(TripStats())
    val tripStats = _tripStats.asStateFlow().distinctUntilChanged()

    private var currentTripId: String? = null
    private var startTime: Long = 0
    private var routePoints = mutableListOf<LatLng>()
    private var telemetrySnapshots = mutableListOf<TelemetrySnapshot>()
    private var maxSpeed: Float = 0f
    private var totalDistance: Float = 0f
    private var lastLocation: LatLng? = null
    private var navigationProvider: NavigationProvider? = null

    data class TripStats(
        val distanceKm: Float = 0f,
        val durationMinutes: Long = 0,
        val averageSpeedKmh: Float = 0f,
        val maxSpeedKmh: Float = 0f,
        val currentSpeedKmh: Float = 0f,
        val elevationGain: Float = 0f
    )

    suspend fun startTrip(
        bikeId: String,
        name: String,
        startLocation: LatLng,
        provider: NavigationProvider? = null
    ): Trip {
        currentTripId = UUID.randomUUID().toString()
        startTime = System.currentTimeMillis()
        routePoints = mutableListOf(startLocation)
        telemetrySnapshots = mutableListOf()
        maxSpeed = 0f
        totalDistance = 0f
        lastLocation = startLocation
        navigationProvider = provider

        _isTracking.value = true

        val trip = Trip(
            id = currentTripId!!,
            bikeId = bikeId,
            name = name,
            startTime = startTime,
            endTime = null,
            startLocation = startLocation,
            endLocation = null,
            distanceMeters = 0f,
            durationSeconds = 0,
            averageSpeedKmh = 0f,
            maxSpeedKmh = 0f,
            totalElevationGain = 0f,
            caloriesBurned = 0f,
            routePoints = routePoints.toList(),
            telemetrySnapshots = telemetrySnapshots.toList(),
            navigationProvider = provider,
            isSynced = false,
            syncedAt = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        _currentTrip.value = trip
        return trip
    }

    fun updateLocation(location: LatLng, speedKmh: Float) {
        if (!_isTracking.value) return

        // Calculate distance from last location
        lastLocation?.let { last ->
            val distance = calculateDistance(last, location)
            totalDistance += distance
        }

        routePoints.add(location)
        lastLocation = location
        maxSpeed = maxOf(maxSpeed, speedKmh)

        val currentTrip = _currentTrip.value?.copy(
            distanceMeters = totalDistance,
            durationSeconds = (System.currentTimeMillis() - startTime) / 1000,
            maxSpeedKmh = maxSpeed,
            averageSpeedKmh = if ((System.currentTimeMillis() - startTime) > 0) {
                (totalDistance / 1000f) / ((System.currentTimeMillis() - startTime) / 3600000f)
            } else 0f,
            routePoints = routePoints.toList(),
            updatedAt = System.currentTimeMillis()
        )

        currentTrip?.let { _currentTrip.value = it }
        updateStats(speedKmh)
    }

    fun addTelemetrySnapshot(snapshot: TelemetrySnapshot) {
        if (!_isTracking.value) return
        telemetrySnapshots.add(snapshot)

        val currentTrip = _currentTrip.value?.copy(
            telemetrySnapshots = telemetrySnapshots.toList(),
            updatedAt = System.currentTimeMillis()
        )
        currentTrip?.let { _currentTrip.value = it }
    }

    private fun updateStats(currentSpeed: Float) {
        val durationMinutes = (System.currentTimeMillis() - startTime) / 60000
        _tripStats.value = TripStats(
            distanceKm = totalDistance / 1000f,
            durationMinutes = durationMinutes,
            averageSpeedKmh = if (durationMinutes > 0) (totalDistance / 1000f) / (durationMinutes / 60f) else 0f,
            maxSpeedKmh = maxSpeed,
            currentSpeedKmh = currentSpeed,
            elevationGain = 0f // Would calculate from GPS altitude
        )
    }

    suspend fun endTrip(endLocation: LatLng): Trip? {
        if (!_isTracking.value || currentTripId == null) return null

        _isTracking.value = false

        val finalTrip = _currentTrip.value?.copy(
            endTime = System.currentTimeMillis(),
            endLocation = endLocation,
            distanceMeters = totalDistance,
            durationSeconds = (System.currentTimeMillis() - startTime) / 1000,
            averageSpeedKmh = if ((System.currentTimeMillis() - startTime) > 0) {
                (totalDistance / 1000f) / ((System.currentTimeMillis() - startTime) / 3600000f)
            } else 0f,
            maxSpeedKmh = maxSpeed,
            routePoints = routePoints.toList(),
            telemetrySnapshots = telemetrySnapshots.toList(),
            updatedAt = System.currentTimeMillis()
        )

        finalTrip?.let {
            tripRepository.saveTrip(it)
            _currentTrip.value = it
        }

        // Reset state
        currentTripId = null
        routePoints.clear()
        telemetrySnapshots.clear()
        maxSpeed = 0f
        totalDistance = 0f
        lastLocation = null
        navigationProvider = null

        _tripStats.value = TripStats()

        return finalTrip
    }

    suspend fun cancelTrip() {
        if (!_isTracking.value) return
        _isTracking.value = false
        _currentTrip.value = null
        currentTripId = null
        routePoints.clear()
        telemetrySnapshots.clear()
        maxSpeed = 0f
        totalDistance = 0f
        lastLocation = null
        navigationProvider = null
        _tripStats.value = TripStats()
    }

    fun getTripHistory(bikeId: String) = tripRepository.observeTripsByBike(bikeId)

    fun getTripSummaries(bikeId: String, limit: Int) = tripRepository.observeTripSummaries(bikeId, limit)

    suspend fun syncTrip(tripId: String) {
        tripRepository.markTripSynced(tripId)
    }

    suspend fun deleteTrip(tripId: String) {
        tripRepository.deleteTrip(tripId)
    }

    private fun calculateDistance(from: LatLng, to: LatLng): Float {
        val R = 6371000f // Earth radius in meters
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val deltaLat = Math.toRadians(to.latitude - from.latitude)
        val deltaLon = Math.toRadians(to.longitude - from.longitude)

        val a = Math.sin(deltaLat / 2).toFloat().pow(2) +
                Math.cos(lat1).toFloat() * Math.cos(lat2).toFloat() *
                Math.sin(deltaLon / 2).toFloat().pow(2)
        val c = 2 * Math.atan2(Math.sqrt(a.toDouble()), Math.sqrt((1 - a).toDouble()))

        return (R * c).toFloat()
    }
}