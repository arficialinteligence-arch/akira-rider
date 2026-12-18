package com.akira.rider.core.domain.usecase

import com.akira.rider.core.data.model.BikeTelemetry
import com.akira.rider.core.data.model.CommandType
import com.akira.rider.core.domain.repository.BikeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BikeDiagnosticsUseCase @Inject constructor(
    private val bikeRepository: BikeRepository,
    private val connectivityUseCase: ConnectivityUseCase,
    private val scope: CoroutineScope
) {

    private val _engineDiagnostics = MutableStateFlow<EngineDiagnostics>(EngineDiagnostics())
    val engineDiagnostics = _engineDiagnostics.asStateFlow().distinctUntilChanged()

    private val _electricalDiagnostics = MutableStateFlow<ElectricalDiagnostics>(ElectricalDiagnostics())
    val electricalDiagnostics = _electricalDiagnostics.asStateFlow().distinctUntilChanged()

    private val _brakesDiagnostics = MutableStateFlow<BrakesDiagnostics>(BrakesDiagnostics())
    val brakesDiagnostics = _brakesDiagnostics.asStateFlow().distinctUntilChanged()

    private val _suspensionDiagnostics = MutableStateFlow<SuspensionDiagnostics>(SuspensionDiagnostics())
    val suspensionDiagnostics = _suspensionDiagnostics.asStateFlow().distinctUntilChanged()

    private val _overallHealth = MutableStateFlow<OverallHealth>(OverallHealth.UNKNOWN)
    val overallHealth = _overallHealth.asStateFlow().distinctUntilChanged()

    private val _activeErrors = MutableStateFlow<List<DiagnosticError>>(emptyList())
    val activeErrors = _activeErrors.asStateFlow().distinctUntilChanged()

    init {
        observeTelemetry()
    }

    private fun observeTelemetry() {
        scope.launch(Dispatchers.IO) {
            connectivityUseCase.telemetryFlow.collect { telemetry ->
                updateDiagnostics(telemetry)
            }
        }
    }

    private fun updateDiagnostics(telemetry: BikeTelemetry) {
        // Engine
        val engineStatus = when {
            telemetry.engineTemp > 115 -> ComponentStatus.CRITICAL
            telemetry.engineTemp > 105 -> ComponentStatus.WARNING
            telemetry.engineTemp < 60 -> ComponentStatus.COLD
            else -> ComponentStatus.OK
        }

        val rpmStatus = when {
            telemetry.rpm > 9000 -> ComponentStatus.WARNING
            telemetry.rpm > 7500 -> ComponentStatus.CAUTION
            else -> ComponentStatus.OK
        }

        _engineDiagnostics.value = EngineDiagnostics(
            temperature = telemetry.engineTemp,
            rpm = telemetry.rpm,
            throttlePosition = telemetry.throttlePosition,
            gearPosition = telemetry.gearPosition,
            temperatureStatus = engineStatus,
            rpmStatus = rpmStatus
        )

        // Electrical
        val batteryStatus = when {
            telemetry.batteryVoltage < 11.5 -> ComponentStatus.CRITICAL
            telemetry.batteryVoltage < 12.0 -> ComponentStatus.WARNING
            telemetry.batteryVoltage > 14.8 -> ComponentStatus.WARNING
            else -> ComponentStatus.OK
        }

        val fuelStatus = when {
            telemetry.fuelLevel < 5 -> ComponentStatus.CRITICAL
            telemetry.fuelLevel < 15 -> ComponentStatus.WARNING
            else -> ComponentStatus.OK
        }

        _electricalDiagnostics.value = ElectricalDiagnostics(
            batteryVoltage = telemetry.batteryVoltage,
            fuelLevel = telemetry.fuelLevel,
            batteryStatus = batteryStatus,
            fuelStatus = fuelStatus
        )

        // Brakes
        val frontBrakeStatus = when {
            telemetry.frontBrakePressure > 90 -> ComponentStatus.WARNING
            telemetry.frontBrakePressure < 5 -> ComponentStatus.CAUTION
            else -> ComponentStatus.OK
        }

        val rearBrakeStatus = when {
            telemetry.rearBrakePressure > 90 -> ComponentStatus.WARNING
            telemetry.rearBrakePressure < 5 -> ComponentStatus.CAUTION
            else -> ComponentStatus.OK
        }

        _brakesDiagnostics.value = BrakesDiagnostics(
            frontPressure = telemetry.frontBrakePressure,
            rearPressure = telemetry.rearBrakePressure,
            absStatus = telemetry.absStatus == 1,
            tcStatus = telemetry.tcStatus == 1,
            frontStatus = frontBrakeStatus,
            rearStatus = rearBrakeStatus
        )

        // Suspension
        val frontSuspensionStatus = when {
            telemetry.frontSuspensionTravel > 110 -> ComponentStatus.WARNING
            telemetry.frontSuspensionTravel < 10 -> ComponentStatus.CAUTION
            else -> ComponentStatus.OK
        }

        val rearSuspensionStatus = when {
            telemetry.rearSuspensionTravel > 110 -> ComponentStatus.WARNING
            telemetry.rearSuspensionTravel < 10 -> ComponentStatus.CAUTION
            else -> ComponentStatus.OK
        }

        _suspensionDiagnostics.value = SuspensionDiagnostics(
            frontTravel = telemetry.frontSuspensionTravel,
            rearTravel = telemetry.rearSuspensionTravel,
            frontStatus = frontSuspensionStatus,
            rearStatus = rearSuspensionStatus
        )

        // Overall health
        val statuses = listOf(
            engineStatus, rpmStatus, batteryStatus, fuelStatus,
            frontBrakeStatus, rearBrakeStatus, frontSuspensionStatus, rearSuspensionStatus
        )

        _overallHealth.value = when {
            statuses.any { it == ComponentStatus.CRITICAL } -> OverallHealth.CRITICAL
            statuses.any { it == ComponentStatus.WARNING } -> OverallHealth.WARNING
            statuses.any { it == ComponentStatus.CAUTION } -> OverallHealth.CAUTION
            else -> OverallHealth.OK
        }

        // Errors
        val errors = mutableListOf<DiagnosticError>()
        if (telemetry.engineTemp > 115) errors.add(DiagnosticError("ENGINE_OVERHEAT", "Engine temperature critical: ${telemetry.engineTemp}°C", DiagnosticSeverity.CRITICAL))
        if (telemetry.batteryVoltage < 11.5) errors.add(DiagnosticError("LOW_BATTERY", "Battery voltage critical: ${telemetry.batteryVoltage}V", DiagnosticSeverity.CRITICAL))
        if (telemetry.fuelLevel < 5) errors.add(DiagnosticError("LOW_FUEL", "Fuel level critical: ${telemetry.fuelLevel}%", DiagnosticSeverity.CRITICAL))
        if (telemetry.rpm > 9000) errors.add(DiagnosticError("HIGH_RPM", "RPM in red zone: ${telemetry.rpm}", DiagnosticSeverity.WARNING))
        telemetry.errorCodes.forEach { code ->
            errors.add(DiagnosticError(code, "OEM Error: $code", DiagnosticSeverity.WARNING))
        }
        _activeErrors.value = errors
    }

    suspend fun requestFullDiagnostics() {
        connectivityUseCase.requestDiagnostics()
    }

    suspend fun clearErrors() {
        _activeErrors.value = emptyList()
    }

    data class EngineDiagnostics(
        val temperature: Float = 0f,
        val rpm: Int = 0,
        val throttlePosition: Float = 0f,
        val gearPosition: Int = 0,
        val temperatureStatus: ComponentStatus = ComponentStatus.UNKNOWN,
        val rpmStatus: ComponentStatus = ComponentStatus.UNKNOWN
    )

    data class ElectricalDiagnostics(
        val batteryVoltage: Float = 0f,
        val fuelLevel: Float = 0f,
        val batteryStatus: ComponentStatus = ComponentStatus.UNKNOWN,
        val fuelStatus: ComponentStatus = ComponentStatus.UNKNOWN
    )

    data class BrakesDiagnostics(
        val frontPressure: Float = 0f,
        val rearPressure: Float = 0f,
        val absStatus: Boolean = false,
        val tcStatus: Boolean = false,
        val frontStatus: ComponentStatus = ComponentStatus.UNKNOWN,
        val rearStatus: ComponentStatus = ComponentStatus.UNKNOWN
    )

    data class SuspensionDiagnostics(
        val frontTravel: Float = 0f,
        val rearTravel: Float = 0f,
        val frontStatus: ComponentStatus = ComponentStatus.UNKNOWN,
        val rearStatus: ComponentStatus = ComponentStatus.UNKNOWN
    )

    enum class ComponentStatus { UNKNOWN, OK, CAUTION, WARNING, CRITICAL, COLD }

    enum class OverallHealth { UNKNOWN, OK, CAUTION, WARNING, CRITICAL }

    enum class DiagnosticSeverity { INFO, WARNING, CRITICAL }

    data class DiagnosticError(
        val code: String,
        val message: String,
        val severity: DiagnosticSeverity
    )
}