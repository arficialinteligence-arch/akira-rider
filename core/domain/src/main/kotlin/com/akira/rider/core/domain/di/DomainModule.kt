package com.akira.rider.core.domain.di

import com.akira.rider.core.domain.usecase.BikeDiagnosticsUseCase
import com.akira.rider.core.domain.usecase.ConnectivityUseCase
import com.akira.rider.core.domain.usecase.NavigationUseCase
import com.akira.rider.core.domain.usecase.ThemingUseCase
import com.akira.rider.core.domain.usecase.TripTrackingUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    @Provides
    @Singleton
    fun provideConnectivityUseCase(useCase: ConnectivityUseCase): ConnectivityUseCase = useCase

    @Provides
    @Singleton
    fun provideNavigationUseCase(useCase: NavigationUseCase): NavigationUseCase = useCase

    @Provides
    @Singleton
    fun provideTripTrackingUseCase(useCase: TripTrackingUseCase): TripTrackingUseCase = useCase

    @Provides
    @Singleton
    fun provideBikeDiagnosticsUseCase(useCase: BikeDiagnosticsUseCase): BikeDiagnosticsUseCase = useCase

    @Provides
    @Singleton
    fun provideThemingUseCase(useCase: ThemingUseCase): ThemingUseCase = useCase
}