package com.akira.rider.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.akira.rider.core.data.db.converters.Converters
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "bike_profiles")
@TypeConverters(Converters::class)
data class BikeProfileEntity(
    @PrimaryKey val id: String = "primary_bike",
    val name: String,
    val model: String,
    val year: Int,
    val vin: String?,
    val bleMacAddress: String,
    val bleServiceUuid: String,
    val bleCharacteristicUuid: String,
    val firmwareVersion: String?,
    val hardwareVersion: String?,
    val isConnected: Boolean = false,
    val lastConnectedAt: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "bike_telemetry")
@TypeConverters(Converters::class)
data class BikeTelemetryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bikeId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val rpm: Int,
    val speed: Float,
    val engineTemp: Float,
    val batteryVoltage: Float,
    val fuelLevel: Float,
    val gearPosition: Int,
    val throttlePosition: Float,
    val frontBrakePressure: Float,
    val rearBrakePressure: Float,
    val frontSuspensionTravel: Float,
    val rearSuspensionTravel: Float,
    val absStatus: Int,
    val tcStatus: Int,
    val errorCodes: String, // JSON array
    val isValid: Boolean = true
)

@Serializable
data class BikeProfile(
    val id: String,
    val name: String,
    val model: String,
    val year: Int,
    val vin: String?,
    val bleMacAddress: String,
    val bleServiceUuid: String,
    val bleCharacteristicUuid: String,
    val firmwareVersion: String?,
    val hardwareVersion: String?,
    val isConnected: Boolean,
    val lastConnectedAt: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    companion object {
        fun fromEntity(entity: BikeProfileEntity): BikeProfile = BikeProfile(
            id = entity.id,
            name = entity.name,
            model = entity.model,
            year = entity.year,
            vin = entity.vin,
            bleMacAddress = entity.bleMacAddress,
            bleServiceUuid = entity.bleServiceUuid,
            bleCharacteristicUuid = entity.bleCharacteristicUuid,
            firmwareVersion = entity.firmwareVersion,
            hardwareVersion = entity.hardwareVersion,
            isConnected = entity.isConnected,
            lastConnectedAt = entity.lastConnectedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(): BikeProfileEntity = BikeProfileEntity(
        id = id,
        name = name,
        model = model,
        year = year,
        vin = vin,
        bleMacAddress = bleMacAddress,
        bleServiceUuid = bleServiceUuid,
        bleCharacteristicUuid = bleCharacteristicUuid,
        firmwareVersion = firmwareVersion,
        hardwareVersion = hardwareVersion,
        isConnected = isConnected,
        lastConnectedAt = lastConnectedAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Serializable
data class BikeTelemetry(
    val id: Long,
    val bikeId: String,
    val timestamp: Long,
    val rpm: Int,
    val speed: Float,
    val engineTemp: Float,
    val batteryVoltage: Float,
    val fuelLevel: Float,
    val gearPosition: Int,
    val throttlePosition: Float,
    val frontBrakePressure: Float,
    val rearBrakePressure: Float,
    val frontSuspensionTravel: Float,
    val rearSuspensionTravel: Float,
    val absStatus: Int,
    val tcStatus: Int,
    val errorCodes: List<String>,
    val isValid: Boolean
) {
    companion object {
        fun fromEntity(entity: BikeTelemetryEntity): BikeTelemetry = BikeTelemetry(
            id = entity.id,
            bikeId = entity.bikeId,
            timestamp = entity.timestamp,
            rpm = entity.rpm,
            speed = entity.speed,
            engineTemp = entity.engineTemp,
            batteryVoltage = entity.batteryVoltage,
            fuelLevel = entity.fuelLevel,
            gearPosition = entity.gearPosition,
            throttlePosition = entity.throttlePosition,
            frontBrakePressure = entity.frontBrakePressure,
            rearBrakePressure = entity.rearBrakePressure,
            frontSuspensionTravel = entity.frontSuspensionTravel,
            rearSuspensionTravel = entity.rearSuspensionTravel,
            absStatus = entity.absStatus,
            tcStatus = entity.tcStatus,
            errorCodes = kotlinx.serialization.json.Json.decodeFromString(entity.errorCodes),
            isValid = entity.isValid
        )
    }

    fun toEntity(): BikeTelemetryEntity = BikeTelemetryEntity(
        id = id,
        bikeId = bikeId,
        timestamp = timestamp,
        rpm = rpm,
        speed = speed,
        engineTemp = engineTemp,
        batteryVoltage = batteryVoltage,
        fuelLevel = fuelLevel,
        gearPosition = gearPosition,
        throttlePosition = throttlePosition,
        frontBrakePressure = frontBrakePressure,
        rearBrakePressure = rearBrakePressure,
        frontSuspensionTravel = frontSuspensionTravel,
        rearSuspensionTravel = rearSuspensionTravel,
        absStatus = absStatus,
        tcStatus = tcStatus,
        errorCodes = kotlinx.serialization.json.Json.encodeToString(errorCodes),
        isValid = isValid
    )
}

@Serializable
data class ConnectionState(
    val isConnected: Boolean,
    val isConnecting: Boolean,
    val lastError: String?,
    val signalStrength: Int, // 0-100
    val reconnectAttempt: Int,
    val nextReconnectIn: Long
)

@Serializable
data class BikeCommand(
    val type: CommandType,
    val payload: ByteArray,
    val requiresResponse: Boolean = true,
    val timeoutMs: Long = 5000
)

@Serializable
enum class CommandType(val code: Byte) {
    HANDSHAKE(0x01),
    REQUEST_TELEMETRY(0x02),
    SET_RIDING_MODE(0x03),
    SET_SUSPENSION(0x04),
    SET_ABS(0x05),
    SET_TC(0x06),
    REQUEST_DIAGNOSTICS(0x07),
    FLASH_LIGHTS(0x08),
    HORN(0x09),
    CUSTOM(0xFF)
}