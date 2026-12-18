package com.akira.rider.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.akira.rider.service.BleConnectionService
import com.akira.rider.service.LocationTrackingService
import com.akira.rider.service.TripRecordingService

class BootCompleteReceiver : BroadcastReceiver() {

    private val TAG = "BootCompleteReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d(TAG, "Received boot action: $action")

        when (action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_QUICKBOOT_POWERON -> {
                // Restart services if they were running
                restartServices(context)
            }
        }
    }

    private fun restartServices(context: Context) {
        // Check if services should be auto-restarted
        // This would typically check shared preferences for "wasRunning" flags

        // For now, just log that we would restart
        Log.d(TAG, "Services would be restarted here if they were active before boot")

        /* Example implementation:
        val prefs = context.getSharedPreferences("service_state", Context.MODE_PRIVATE)

        if (prefs.getBoolean("ble_service_running", false)) {
            val bikeJson = prefs.getString("current_bike", "")
            if (bikeJson.isNotEmpty()) {
                val bike = Gson().fromJson(bikeJson, BikeProfile::class.java)
                context.startForegroundService(Intent(context, BleConnectionService::class.java).apply {
                    putExtra("bike", bike)
                })
            }
        }

        if (prefs.getBoolean("location_service_running", false)) {
            val interval = prefs.getLong("location_interval", 2000)
            context.startForegroundService(Intent(context, LocationTrackingService::class.java).apply {
                putExtra("interval", interval)
            })
        }
        */
    }
}