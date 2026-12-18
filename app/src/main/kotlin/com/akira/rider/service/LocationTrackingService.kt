package com.akira.rider.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.akira.rider.R
import com.akira.rider.core.data.model.LatLng
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import javax.inject.Inject

class LocationTrackingService : LifecycleService() {

    private val TAG = "LocationTrackingService"
    private val NOTIFICATION_ID = 1002
    private val CHANNEL_ID = "location_tracking_channel"

    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationRequest: LocationRequest? = null
    private var locationCallback: LocationCallback? = null

    private var isTracking = false
    private var updateIntervalMs = 2000L
    private var priority = Priority.PRIORITY_HIGH_ACCURACY

    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private val locationChannel = Channel<LatLng>(capacity = 100)

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
        createLocationRequest()
        createLocationCallback()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "GPS Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background GPS tracking for trip recording"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createLocationRequest() {
        locationRequest = LocationRequest.Builder()
            .setIntervalMillis(updateIntervalMs)
            .setMinUpdateIntervalMillis(updateIntervalMs / 2)
            .setPriority(priority)
            .setMaxUpdateAgeMillis(updateIntervalMs * 2)
            .build()
    }

    private fun createLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    val latLng = LatLng(location.latitude, location.longitude)
                    scope.launch {
                        locationChannel.send(latLng)
                    }
                }
            }
        }
    }

    fun startTracking(intervalMs: Long = 2000L, priority: Int = Priority.PRIORITY_HIGH_ACCURACY) {
        if (isTracking) return

        this.updateIntervalMs = intervalMs
        this.priority = priority
        createLocationRequest()

        val notification = buildNotification("GPS tracking activo", "Intervalo: ${intervalMs / 1000}s")
        startForeground(NOTIFICATION_ID, notification)

        fusedLocationClient?.requestLocationUpdates(
            locationRequest!!,
            locationCallback!!,
            Looper.getMainLooper()
        )

        isTracking = true
    }

    fun stopTracking() {
        if (!isTracking) return

        fusedLocationClient?.removeLocationUpdates(locationCallback!!)
        stopForeground(true)
        isTracking = false
    }

    fun updateInterval(intervalMs: Long) {
        this.updateIntervalMs = intervalMs
        if (isTracking) {
            createLocationRequest()
            fusedLocationClient?.requestLocationUpdates(
                locationRequest!!,
                locationCallback!!,
                Looper.getMainLooper()
            )
        }
    }

    fun getLocationChannel(): Channel<LatLng> = locationChannel

    private fun buildNotification(title: String, text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_gps_active)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopTracking()
        scope.cancel()
        super.onDestroy()
    }
}