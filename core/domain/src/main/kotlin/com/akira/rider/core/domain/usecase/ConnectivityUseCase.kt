package com.akira.rider.core.domain.usecase

import com.akira.rider.core.data.model.BikeProfile
import com.akira.rider.core.data.model.BikeTelemetry
import com.akira.rider.core.data.model.CommandType
import com.akira.rider.core.data.model.ConnectionState
import com.akira.rider.core.domain.repository.BikeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectivityUseCase @Inject constructor(
    private val bikeRepository: BikeRepository,
    private val scope: CoroutineScope
) {

    private val _connectionState = MutableStateFlow(ConnectionState(
        isConnected = false,
        isConnecting = false,
        lastError = null,
        signalStrength = 0,
        reconnectAttempt = 0,
        nextReconnectIn = 0
    ))
    val connectionState: Flow<ConnectionState> = _connectionState.distinctUntilChanged()

    private val _telemetryChannel = Channel<BikeTelemetry>(capacity = 100)
    val telemetryFlow: Flow<BikeTelemetry> = _telemetryChannel.receiveAsFlow()

    private var currentBike: BikeProfile? = null
    private var reconnectJob: kotlinx.coroutines.Job? = null
    private val maxReconnectAttempts = 10
    private val baseReconnectDelayMs = 1000L

    fun observeBikeProfile(bikeId: String): Flow<BikeProfile?> = bikeRepository.observeBikeProfile(bikeId)

    fun observeConnectedBike(): Flow<BikeProfile?> = bikeRepository.observeConnectedBike()

    fun observeTelemetry(bikeId: String): Flow<BikeTelemetry?> = bikeRepository.observeLatestTelemetry(bikeId)

    fun observeTelemetryHistory(bikeId: String, limit: Int): Flow<List<BikeTelemetry>> =
        bikeRepository.observeTelemetryHistory(bikeId, limit)

    suspend fun connect(bike: BikeProfile) {
        currentBike = bike
        _connectionState.value = _connectionState.value.copy(isConnecting = true, lastError = null)

        // Simulate BLE connection - in real implementation, this would call BleConnectionService
        scope.launch(Dispatchers.IO) {
            try {
                // Attempt connection with exponential backoff
                var attempt = 0
                while (attempt < maxReconnectAttempts) {
                    attempt++
                    val delay = calculateBackoff(attempt)
                    _connectionState.value = _connectionState.value.copy(
                        reconnectAttempt = attempt,
                        nextReconnectIn = delay
                    )

                    // Simulate connection attempt
                    kotlinx.coroutines.delay(delay)

                    // In real implementation: check if BLE connected
                    // For now, simulate success on 3rd attempt
                    if (attempt >= 3) {
                        _connectionState.value = _connectionState.value.copy(
                            isConnected = true,
                            isConnecting = false,
                            signalStrength = 85,
                            reconnectAttempt = 0,
                            nextReconnectIn = 0
                        )
                        bikeRepository.updateConnectionState(bike.id, true)
                        startTelemetryStreaming(bike)
                        return@launch
                    }
                }

                // All attempts failed
                _connectionState.value = _connectionState.value.copy(
                    isConnecting = false,
                    lastError = "Max reconnection attempts reached",
                    isConnected = false
                )
            } catch (e: Exception) {
                _connectionState.value = _connectionState.value.copy(
                    isConnecting = false,
                    lastError = e.message,
                    isConnected = false
                )
            }
        }
    }

    suspend fun disconnect() {
        reconnectJob?.cancel()
        reconnectJob = null
        currentBike = null
        _connectionState.value = ConnectionState(
            isConnected = false,
            isConnecting = false,
            lastError = null,
            signalStrength = 0,
            reconnectAttempt = 0,
            nextReconnectIn = 0
        )
        _telemetryChannel.close()
    }

    suspend fun sendCommand(type: CommandType, payload: ByteArray = ByteArray(0)): Boolean {
        // In real implementation, this would send via BLE characteristic
        // For now, simulate success
        return true
    }

    suspend fun requestTelemetry() {
        sendCommand(CommandType.REQUEST_TELEMETRY)
    }

    suspend fun setRidingMode(mode: Int) {
        sendCommand(CommandType.SET_RIDING_MODE, intToBytes(mode))
    }

    suspend fun setSuspensionMode(mode: Int) {
        sendCommand(CommandType.SET_SUSPENSION, intToBytes(mode))
    }

    suspend fun setAbsEnabled(enabled: Boolean) {
        sendCommand(CommandType.SET_ABS, booleanToBytes(enabled))
    }

    suspend fun setTcEnabled(enabled: Boolean) {
        sendCommand(CommandType.SET_TC, booleanToBytes(enabled))
    }

    suspend fun requestDiagnostics() {
        sendCommand(CommandType.REQUEST_DIAGNOSTICS)
    }

    private fun calculateBackoff(attempt: Int): Long {
        return (baseReconnectDelayMs * Math.pow(2.0, attempt - 1).toLong()).coerceAtMost(30000)
    }

    private fun startTelemetryStreaming(bike: BikeProfile) {
        scope.launch(Dispatchers.IO) {
            while (isActive && _connectionState.value.isConnected) {
                // Request telemetry every 500ms
                requestTelemetry()

                // In real implementation, telemetry would come via BLE notification
                // For now, simulate with mock data
                val mockTelemetry = generateMockTelemetry(bike.id)
                _telemetryChannel.send(mockTelemetry)
                bikeRepository.saveTelemetry(mockTelemetry)

                kotlinx.coroutines.delay(500)
            }
        }
    }

    private fun generateMockTelemetry(bikeId: String): BikeTelemetry {
        import kotlin.random.Random
        return BikeTelemetry(
            id = 0,
            bikeId = bikeId,
            timestamp = System.currentTimeMillis(),
            rpm = Random.nextInt(800, 8000),
            speed = Random.nextFloat() * 180,
            engineTemp = 85f + Random.nextFloat() * 20,
            batteryVoltage = 12.0f + Random.nextFloat() * 2.5f,
            fuelLevel = Random.nextFloat() * 100,
            gearPosition = Random.nextInt(0, 7),
            throttlePosition = Random.nextFloat() * 100,
            frontBrakePressure = Random.nextFloat() * 100,
            rearBrakePressure = Random.nextFloat() * 100,
            frontSuspensionTravel = Random.nextFloat() * 120,
            rearSuspensionTravel = Random.nextFloat() * 120,
            absStatus = 1,
            tcStatus = 1,
            errorCodes = emptyList(),
            isValid = true
        )
    }

    private fun intToBytes(value: Int): ByteArray = ByteArray(4) { (value shr (it * 8)).toByte() }
    private fun booleanToBytes(value: Boolean): ByteArray = ByteArray(1) { if (value) 1 else 0 }
}