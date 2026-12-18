package com.akira.rider.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.akira.rider.R
import com.akira.rider.core.data.model.BikeProfile
import com.akira.rider.core.data.model.CommandType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

class BleConnectionService : LifecycleService() {

    private val TAG = "BleConnectionService"

    // Notification
    private val NOTIFICATION_ID = 1001
    private val CHANNEL_ID = "ble_connection_channel"

    // BLE
    private var bluetoothManager: BluetoothManager? = null
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private var bluetoothGatt: BluetoothGatt? = null
    private var gattCharacteristic: BluetoothGattCharacteristic? = null

    // State
    private var currentBike: BikeProfile? = null
    private var connectionState = ConnectionState.DISCONNECTED
    private var reconnectAttempt = 0
    private val maxReconnectAttempts = 10
    private val baseReconnectDelayMs = 1000L

    // Coroutines
    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private val commandChannel = Channel<BleCommand>(capacity = 50)
    private val notificationChannel = Channel<NotificationUpdate>(capacity = 10)

    // Handler for UI updates
    private val handler = Handler(Looper.getMainLooper())

    enum class ConnectionState {
        DISCONNECTED, SCANNING, CONNECTING, CONNECTED, DISCONNECTING
    }

    data class BleCommand(
        val type: CommandType,
        val payload: ByteArray,
        val callback: ((Boolean) -> Unit)?
    )

    data class NotificationUpdate(
        val state: ConnectionState,
        val message: String,
        val signalStrength: Int = 0
    )

    override fun onCreate() {
        super.onCreate()
        initializeBluetooth()
        createNotificationChannel()
        startForegroundService()
        startCommandProcessor()
        startNotificationProcessor()
    }

    private fun initializeBluetooth() {
        bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager?.adapter
        bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "BLE Connection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Royal Enfield BLE connection status"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundService() {
        val notification = buildNotification(ConnectionState.DISCONNECTED, "Iniciando...", 0)
        startForeground(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(state: ConnectionState, message: String, signalStrength: Int): Notification {
        val icon = when (state) {
            ConnectionState.CONNECTED -> R.drawable.ic_ble_connected
            ConnectionState.CONNECTING, ConnectionState.SCANNING -> R.drawable.ic_ble_connecting
            else -> R.drawable.ic_ble_disconnected
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle("Akira Rider - Conexión BLE")
            .setContentText(message)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun updateNotification(state: ConnectionState, message: String, signalStrength: Int = 0) {
        handler.post {
            val notification = buildNotification(state, message, signalStrength)
            val manager = getSystemService(NotificationManager::class.java)
            manager.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun startCommandProcessor() {
        scope.launch {
            for (command in commandChannel) {
                sendBleCommand(command)
            }
        }
    }

    private fun startNotificationProcessor() {
        scope.launch {
            for (update in notificationChannel) {
                updateNotification(update.state, update.message, update.signalStrength)
            }
        }
    }

    private fun sendBleCommand(command: BleCommand) {
        gattCharacteristic?.let { characteristic ->
            characteristic.value = command.payload
            val success = bluetoothGatt?.writeCharacteristic(characteristic) ?: false
            command.callback?.invoke(success)
        } ?: command.callback?.invoke(false)
    }

    fun connect(bike: BikeProfile) {
        currentBike = bike
        reconnectAttempt = 0
        scope.launch { attemptConnection() }
    }

    private fun attemptConnection() {
        connectionState = ConnectionState.SCANNING
        notificationChannel.trySend(NotificationUpdate(connectionState, "Escaneando moto...", 0))

        val filters = mutableListOf<ScanFilter>()
        if (currentBike?.bleMacAddress != null) {
            filters.add(
                ScanFilter.Builder()
                    .setDeviceAddress(currentBike!!.bleMacAddress)
                    .build()
            )
        }

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .build()

        bluetoothLeScanner?.startScan(filters, settings, scanCallback)
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            if (result.device.address == currentBike?.bleMacAddress) {
                bluetoothLeScanner?.stopScan(this)
                connectionState = ConnectionState.CONNECTING
                notificationChannel.trySend(NotificationUpdate(connectionState, "Conectando...", 0))
                result.device.connectGatt(applicationContext, false, gattCallback)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "Scan failed: $errorCode")
            scheduleReconnect()
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                handler.post {
                    gatt.discoverServices()
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                connectionState = ConnectionState.DISCONNECTED
                notificationChannel.trySend(NotificationUpdate(connectionState, "Desconectado", 0))
                scheduleReconnect()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(UUID.fromString(currentBike?.bleServiceUuid ?: ""))
                if (service != null) {
                    gattCharacteristic = service.getCharacteristic(UUID.fromString(currentBike?.bleCharacteristicUuid ?: ""))
                    if (gattCharacteristic != null) {
                        val success = gatt.setCharacteristicNotification(gattCharacteristic!!, true)
                        if (success) {
                            connectionState = ConnectionState.CONNECTED
                            reconnectAttempt = 0
                            notificationChannel.trySend(NotificationUpdate(connectionState, "Conectado ✓", 85))
                            startTelemetryLoop()
                        }
                    }
                }
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            // Process incoming telemetry data
            processTelemetry(characteristic.value)
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            // Handle write confirmation
        }
    }

    private fun processTelemetry(data: ByteArray?) {
        // Parse OEM telemetry format
        // This would decode the proprietary Royal Enfield protocol
        // For now, emit mock data
    }

    private fun startTelemetryLoop() {
        scope.launch {
            while (connectionState == ConnectionState.CONNECTED) {
                // Request telemetry every 500ms
                sendBleCommand(BleCommand(CommandType.REQUEST_TELEMETRY, ByteArray(0), null))
                delay(500)
            }
        }
    }

    private fun scheduleReconnect() {
        if (reconnectAttempt >= maxReconnectAttempts) {
            notificationChannel.trySend(NotificationUpdate(ConnectionState.DISCONNECTED, "Máximos intentos alcanzados", 0))
            return
        }

        reconnectAttempt++
        val delayMs = (baseReconnectDelayMs * Math.pow(2.0, reconnectAttempt - 1).toLong()).coerceAtMost(30000)

        notificationChannel.trySend(NotificationUpdate(
            ConnectionState.DISCONNECTED,
            "Reconectando en ${delayMs / 1000}s (intento $reconnectAttempt/$maxReconnectAttempts)",
            0
        ))

        scope.launch {
            delay(delayMs)
            attemptConnection()
        }
    }

    fun disconnect() {
        connectionState = ConnectionState.DISCONNECTING
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        gattCharacteristic = null
        connectionState = ConnectionState.DISCONNECTED
        scope.cancel()
    }

    fun sendCommand(type: CommandType, payload: ByteArray = ByteArray(0)): Boolean {
        // Synchronously send command
        return try {
            val result = kotlin.runCatching {
                val channel = Channel<Boolean>(1)
                commandChannel.send(BleCommand(type, payload, { channel.send(it) }))
                channel.receive()
            }
            result.getOrElse(false)
        } catch (e: Exception) {
            false
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        disconnect()
        scope.cancel()
        stopForeground(true)
        super.onDestroy()
    }
}