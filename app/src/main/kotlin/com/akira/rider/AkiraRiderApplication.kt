package com.akira.rider

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.rx3.RxDataStore
import androidx.datastore.preferences.rx3.RxDataStoreBuilder
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.EntryPoint
import javax.inject.Inject
import javax.inject.Singleton

@HiltAndroidApp
class AkiraRiderApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any global configurations here
    }

    companion object {
        @InstallIn(SingletonComponent::class)
        @EntryPoint
        interface AppEntryPoint {
            fun dataStore(): RxDataStore<androidx.datastore.preferences.core.Preferences>
        }

        @Singleton
        class DataStoreProvider @Inject constructor(
            private val context: Context
        ) {
            private val dataStore by lazy {
                RxDataStoreBuilder(context, "akira_rider_preferences").build()
            }

            fun getDataStore(): RxDataStore<androidx.datastore.preferences.core.Preferences> = dataStore
        }
    }
}