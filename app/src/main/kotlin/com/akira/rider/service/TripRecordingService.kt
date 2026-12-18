package com.akira.rider.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.akira.rider.R
import com.akira.rider.core.data.model.LatLng
import com.akira.rider.core.data.model.TelemetrySnapshot
import com.akira.rider.core.data.model.Trip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

class TripRecordingService : LifecycleService() {

    private val TAG = "TripRecordingService"
    private val NOTIFICATION_ID = 1003
    private val CHANNEL_ID = "trip_recording_channel"

    private var currentTrip: Trip? = null
    private var routePoints = mutableListOf<LatLng>()
    private var telemetrySnapshots = mutableListOf<TelemetrySnapshot>()
    private var startTime = 0L
    private var totalDistance = 0.0
    private var maxSpeed = 0.0
    private var lastLocation: LatLng? = null

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private val tripUpdateChannel = Channel<TripUpdate>(capacity = 50)

    data class TripUpdate(
        val distanceKm: Double,
        val durationSeconds: Long,
        val currentSpeed: Double,
        val maxSpeed: Double
    )

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Trip Recording",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active trip recording"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun startTrip(bikeId: String, name: String, startLocation: LatLng, navigationProvider: String? = null) {
        currentTrip = Trip(
            id = UUID.randomUUID().toString(),
            bikeId = bikeId,
            name = name,
            startTime = System.currentTimeMillis(),
            endTime = null,
            startLocation = startLocation,
            endLocation = null,
            distanceMeters = 0f,
            durationSeconds = 0,
            averageSpeedKmh = 0f,
            maxSpeedKmh = 0f,
            totalElevationGain = 0f,
            caloriesBurned = 0f,
            routePoints = mutableListOf(startLocation),
            telemetrySnapshots = mutableListOf(),
            navigationProvider = navigationProvider?.let { com.akira.rider.core.data.model.NavigationProvider.valueOf(it.uppercase()) },
            isSynced = false,
            syncedAt = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        routePoints = mutableListOf(startLocation)
        telemetrySnapshots = mutableListOf()
        startTime = System.currentTimeMillis()
        totalDistance = 0.0
        maxSpeed = 0.0
        lastLocation = startLocation

        val notification = buildNotification("Grabando viaje: $name", "0.0 km • 0:00")
        startForeground(NOTIFICATION_ID, notification)

        scope.launch {
            for (update in tripUpdateChannel) {
                updateNotification(update)
            }
        }
    }

    fun addLocation(location: LatLng, speedKmh: Double) {
        if (currentTrip == null) return

        lastLocation?.let { last ->
            val distance = calculateDistance(last, location)
            totalDistance += distance
        }

        routePoints.add(location)
        lastLocation = location
        maxSpeed = maxOf(maxSpeed, speedKmh)

        val duration = (System.currentTimeMillis() - startTime) / 1000
        val avgSpeed = if (duration > 0) (totalDistance / 1000) / (duration / 3600.0) else 0.0

        currentTrip = currentTrip?.copy(
            distanceMeters = totalDistance.toFloat(),
            durationSeconds = duration,
            averageSpeedKmh = avgSpeed.toFloat(),
            maxSpeedKmh = maxSpeed.toFloat(),
            routePoints = routePoints.toList(),
            updatedAt = System.currentTimeMillis()
        )

        tripUpdateChannel.trySend(TripUpdate(
            distanceKm = totalDistance / 1000,
            durationSeconds = duration,
            currentSpeed = speedKmh,
            maxSpeed = maxSpeed
        ))
    }

    fun addTelemetrySnapshot(snapshot: TelemetrySnapshot) {
        if (currentTrip == null) return
        telemetrySnapshots.add(snapshot)
        currentTrip = currentTrip?.copy(
            telemetrySnapshots = telemetrySnapshots.toList(),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun endTrip(endLocation: LatLng): Trip? {
        if (currentTrip == null) return null

        val finalTrip = currentTrip?.copy(
            endTime = System.currentTimeMillis(),
            endLocation = endLocation,
            distanceMeters = totalDistance.toFloat(),
            durationSeconds = (System.currentTimeMillis() - startTime) / 1000,
            averageSpeedKmh = if ((System.currentTimeMillis() - startTime) > 0) {
                (totalDistance / 1000f) / ((System.currentTimeMillis() - startTime) / 3600000f)
            } else 0f,
            maxSpeedKmh = maxSpeed.toFloat(),
            routePoints = routePoints.toList(),
            telemetrySnapshots = telemetrySnapshots.toList(),
            updatedAt = System.currentTimeMillis()
        )

        stopForeground(true)
        currentTrip = null
        routePoints.clear()
        telemetrySnapshots.clear()
        totalDistance = 0.0
        maxSpeed = 0.0
        lastLocation = null

        return finalTrip
    }

    fun cancelTrip() {
        currentTrip = null
        routePoints.clear()
        telemetrySnapshots.clear()
        totalDistance = 0.0
        maxSpeed = 0.0
        lastLocation = null
        stopForeground(true)
    }

    private fun updateNotification(update: TripUpdate) {
        val notification = buildNotification(
            "Grabando viaje: ${currentTrip?.name ?: ""}",
            String.format("%.1f km • %d:%02d • %.0f km/h",
                update.distanceKm,
                update.durationSeconds / 60,
                update.durationSeconds % 60,
                update.currentSpeed
            )
        )

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(title: String, text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_trip_recording)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun calculateDistance(from: LatLng, to: LatLng): Double {
        val R = 6371000.0 // Earth radius in meters
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val deltaLat = Math.toRadians(to.latitude - from.latitude)
        val deltaLon = Math.toRadians(to.longitude - from.longitude)

        val a = Math.sin(deltaLat / 2).pow(2) +
                Math.cos(lat1) * Math.cos(lat2) *
                Math.sin(deltaLon / 2).pow(2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return R * c
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}