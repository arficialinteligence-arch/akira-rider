package com.akira.rider.di

import android.content.Context
import androidx.datastore.preferences.rx3.RxDataStore
import androidx.datastore.preferences.rx3.RxDataStoreBuilder
import com.akira.rider.core.domain.usecase.ThemingUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): RxDataStore<androidx.datastore.preferences.core.Preferences> {
        return RxDataStoreBuilder(context, "akira_rider_preferences").build()
    }

    @Provides
    @Singleton
    fun provideThemingUseCase(dataStore: RxDataStore<androidx.datastore.preferences.core.Preferences>): ThemingUseCase {
        return ThemingUseCase(dataStore)
    }

    @Provides
    @Singleton
    fun provideCoroutinesScope(): kotlinx.coroutines.CoroutineScope {
        return kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default + kotlinx.coroutines.SupervisorJob())
    }
}