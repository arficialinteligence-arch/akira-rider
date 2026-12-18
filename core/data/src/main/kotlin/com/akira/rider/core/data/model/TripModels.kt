package com.akira.rider.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.akira.rider.core.data.db.converters.Converters
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "trips")
@TypeConverters(Converters::class)
data class TripEntity(
    @PrimaryKey val id: String,
    val bikeId: String,
    val name: String,
    val startTime: Long,
    val endTime: Long?,
    val startLocation: String, // JSON: LatLng
    val endLocation: String?,  // JSON: LatLng
    val distanceMeters: Float,
    val durationSeconds: Long,
    val averageSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val totalElevationGain: Float,
    val caloriesBurned: Float,
    val routePoints: String, // JSON: List<LatLng>
    val telemetrySnapshots: String, // JSON: List<TelemetrySnapshot>
    val navigationProvider: String?, // "maps", "waze", "osmand", "offline"
    val isSynced: Boolean = false,
    val syncedAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "trip_waypoints")
@TypeConverters(Converters::class)
data class TripWaypointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: String,
    val sequence: Int,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val timestamp: Long,
    val speed: Float,
    val rpm: Int,
    val engineTemp: Float
)

@Serializable
data class Trip(
    val id: String,
    val bikeId: String,
    val name: String,
    val startTime: Long,
    val endTime: Long?,
    val startLocation: LatLng,
    val endLocation: LatLng?,
    val distanceMeters: Float,
    val durationSeconds: Long,
    val averageSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val totalElevationGain: Float,
    val caloriesBurned: Float,
    val routePoints: List<LatLng>,
    val telemetrySnapshots: List<TelemetrySnapshot>,
    val navigationProvider: NavigationProvider?,
    val isSynced: Boolean,
    val syncedAt: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    companion object {
        fun fromEntity(entity: TripEntity): Trip = Trip(
            id = entity.id,
            bikeId = entity.bikeId,
            name = entity.name,
            startTime = entity.startTime,
            endTime = entity.endTime,
            startLocation = kotlinx.serialization.json.Json.decodeFromString(entity.startLocation),
            endLocation = kotlinx.serialization.json.Json.decodeFromString(entity.endLocation),
            distanceMeters = entity.distanceMeters,
            durationSeconds = entity.durationSeconds,
            averageSpeedKmh = entity.averageSpeedKmh,
            maxSpeedKmh = entity.maxSpeedKmh,
            totalElevationGain = entity.totalElevationGain,
            caloriesBurned = entity.caloriesBurned,
            routePoints = kotlinx.serialization.json.Json.decodeFromString(entity.routePoints),
            telemetrySnapshots = kotlinx.serialization.json.Json.decodeFromString(entity.telemetrySnapshots),
            navigationProvider = entity.navigationProvider?.let { NavigationProvider.valueOf(it.uppercase()) },
            isSynced = entity.isSynced,
            syncedAt = entity.syncedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(): TripEntity = TripEntity(
        id = id,
        bikeId = bikeId,
        name = name,
        startTime = startTime,
        endTime = endTime,
        startLocation = kotlinx.serialization.json.Json.encodeToString(startLocation),
        endLocation = kotlinx.serialization.json.Json.encodeToString(endLocation),
        distanceMeters = distanceMeters,
        durationSeconds = durationSeconds,
        averageSpeedKmh = averageSpeedKmh,
        maxSpeedKmh = maxSpeedKmh,
        totalElevationGain = totalElevationGain,
        caloriesBurned = caloriesBurned,
        routePoints = kotlinx.serialization.json.Json.encodeToString(routePoints),
        telemetrySnapshots = kotlinx.serialization.json.Json.encodeToString(telemetrySnapshots),
        navigationProvider = navigationProvider?.name.lowercase(),
        isSynced = isSynced,
        syncedAt = syncedAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Serializable
data class TelemetrySnapshot(
    val timestamp: Long,
    val rpm: Int,
    val speed: Float,
    val engineTemp: Float,
    val batteryVoltage: Float,
    val gearPosition: Int,
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class LatLng(
    val latitude: Double,
    val longitude: Double
)

@Serializable
enum class NavigationProvider {
    MAPS, WAZE, OSMAND, OFFLINE
}

@Serializable
data class TripSummary(
    val id: String,
    val name: String,
    val startTime: Long,
    val distanceKm: Float,
    val durationMinutes: Long,
    val averageSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val navigationProvider: NavigationProvider?
)