package com.akira.rider.core.domain.usecase

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.akira.rider.core.data.model.LatLng
import com.akira.rider.core.data.model.NavigationProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavigationUseCase @Inject constructor(
    private val context: Context
) {

    private val _selectedProvider = MutableStateFlow<NavigationProvider>(NavigationProvider.MAPS)
    val selectedProvider = _selectedProvider.asStateFlow().distinctUntilChanged()

    private val _isBackgroundTrackingEnabled = MutableStateFlow(true)
    val isBackgroundTrackingEnabled = _isBackgroundTrackingEnabled.asStateFlow().distinctUntilChanged()

    private val _gpsUpdateIntervalMs = MutableStateFlow(2000L)
    val gpsUpdateIntervalMs = _gpsUpdateIntervalMs.asStateFlow().distinctUntilChanged()

    fun getAvailableProviders(): List<NavigationProvider> {
        val providers = mutableListOf<NavigationProvider>()

        // Check Google Maps
        if (isPackageInstalled("com.google.android.apps.maps")) {
            providers.add(NavigationProvider.MAPS)
        }

        // Check Waze
        if (isPackageInstalled("com.waze")) {
            providers.add(NavigationProvider.WAZE)
        }

        // Check OsmAnd
        if (isPackageInstalled("net.osmand.plus") || isPackageInstalled("net.osmand")) {
            providers.add(NavigationProvider.OSMAND)
        }

        // Offline is always available
        providers.add(NavigationProvider.OFFLINE)

        return providers
    }

    fun setSelectedProvider(provider: NavigationProvider) {
        _selectedProvider.value = provider
    }

    fun setBackgroundTrackingEnabled(enabled: Boolean) {
        _isBackgroundTrackingEnabled.value = enabled
    }

    fun setGpsUpdateInterval(intervalMs: Long) {
        _gpsUpdateIntervalMs.value = intervalMs.coerceIn(1000, 30000)
    }

    fun navigateTo(destination: LatLng, destinationName: String = "Destination") {
        val provider = _selectedProvider.value
        val intent = when (provider) {
            NavigationProvider.MAPS -> createGoogleMapsIntent(destination, destinationName)
            NavigationProvider.WAZE -> createWazeIntent(destination, destinationName)
            NavigationProvider.OSMAND -> createOsmAndIntent(destination, destinationName)
            NavigationProvider.OFFLINE -> createOfflineNavigationIntent(destination, destinationName)
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun navigateToWithOptions(
        destination: LatLng,
        destinationName: String,
        avoidTolls: Boolean = false,
        avoidHighways: Boolean = false,
        preferOffline: Boolean = false
    ) {
        val provider = if (preferOffline && getAvailableProviders().contains(NavigationProvider.OSMAND)) {
            NavigationProvider.OSMAND
        } else {
            _selectedProvider.value
        }

        val intent = when (provider) {
            NavigationProvider.MAPS -> createGoogleMapsIntent(destination, destinationName, avoidTolls, avoidHighways)
            NavigationProvider.WAZE -> createWazeIntent(destination, destinationName)
            NavigationProvider.OSMAND -> createOsmAndIntent(destination, destinationName, avoidTolls, avoidHighways)
            NavigationProvider.OFFLINE -> createOfflineNavigationIntent(destination, destinationName)
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun createGoogleMapsIntent(
        destination: LatLng,
        name: String,
        avoidTolls: Boolean = false,
        avoidHighways: Boolean = false
    ): Intent {
        val uri = "google.navigation:q=${destination.latitude},${destination.longitude}".let { base ->
            val params = mutableListOf<String>()
            if (avoidTolls) params.add("avoid=tolls")
            if (avoidHighways) params.add("avoid=highways")
            if (params.isNotEmpty()) "$base&${params.joinToString("&")}" else base
        }
        return Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            setPackage("com.google.android.apps.maps")
        }
    }

    private fun createWazeIntent(destination: LatLng, name: String): Intent {
        val uri = "waze://?ll=${destination.latitude},${destination.longitude}&navigate=yes"
        return Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            setPackage("com.waze")
        }
    }

    private fun createOsmAndIntent(
        destination: LatLng,
        name: String,
        avoidTolls: Boolean = false,
        avoidHighways: Boolean = false
    ): Intent {
        val uri = "osmand://map?lat=${destination.latitude}&lon=${destination.longitude}&zoom=15".let { base ->
            val params = mutableListOf<String>()
            if (avoidTolls) params.add("avoid_tolls=1")
            if (avoidHighways) params.add("avoid_highways=1")
            if (params.isNotEmpty()) "$base&${params.joinToString("&")}" else base
        }
        return Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            // Try both package names
            val osmandPlus = "net.osmand.plus"
            val osmand = "net.osmand"
            if (isPackageInstalled(osmandPlus)) setPackage(osmandPlus)
            else if (isPackageInstalled(osmand)) setPackage(osmand)
        }
    }

    private fun createOfflineNavigationIntent(destination: LatLng, name: String): Intent {
        // This would launch our own offline navigation activity
        // For now, return a placeholder intent
        return Intent(context, OfflineNavigationActivity::class.java).apply {
            putExtra("destination_lat", destination.latitude)
            putExtra("destination_lon", destination.longitude)
            putExtra("destination_name", name)
        }
    }

    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: android.content.pm.PackageManager.NameNotFoundException) {
            false
        }
    }

    // Placeholder activity for offline navigation
    class OfflineNavigationActivity : android.app.Activity() {
        override fun onCreate(savedInstanceState: android.os.Bundle?) {
            super.onCreate(savedInstanceState)
            // TODO: Implement offline navigation using cached maps
            finish()
        }
    }
}