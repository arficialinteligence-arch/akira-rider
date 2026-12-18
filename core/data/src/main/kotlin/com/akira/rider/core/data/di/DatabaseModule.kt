package com.akira.rider.core.data.di

import android.content.Context
import com.akira.rider.core.data.db.AppDatabase
import com.akira.rider.core.data.repository.BikeRepositoryImpl
import com.akira.rider.core.data.repository.TripRepositoryImpl
import com.akira.rider.core.domain.repository.BikeRepository
import com.akira.rider.core.domain.repository.TripRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase =
        AppDatabase.getInstance(context)

    @Provides
    @Singleton
    fun provideBikeRepository(impl: BikeRepositoryImpl): BikeRepository = impl

    @Provides
    @Singleton
    fun provideTripRepository(impl: TripRepositoryImpl): TripRepository = impl
}