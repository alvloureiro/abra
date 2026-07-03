package com.abra.di

import com.abra.domain.monetization.usecase.CanShowPlacementUseCase
import com.abra.domain.monetization.usecase.LoadBannerAdUseCase
import com.abra.domain.monetization.usecase.ObserveAdConsentStateUseCase
import com.abra.domain.monetization.usecase.ObserveBannerAdUseCase
import com.abra.domain.monetization.usecase.RefreshAdConsentInfoUseCase
import com.abra.domain.monetization.usecase.RequestAdConsentUseCase
import com.abra.domain.monetization.usecase.ResolveLibraryBannerStateUseCase
import com.abra.domain.monetization.usecase.ShowAdPrivacyOptionsUseCase
import com.abra.domain.monetization.repository.AdConsentFormGateway
import com.abra.domain.monetization.repository.AdConsentRepository
import com.abra.domain.monetization.repository.AdRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object MonetizationUseCaseModule {
    @Provides
    fun provideCanShowPlacementUseCase() = CanShowPlacementUseCase()

    @Provides
    fun provideObserveAdConsentStateUseCase(repository: AdConsentRepository) =
        ObserveAdConsentStateUseCase(repository)

    @Provides
    fun provideRefreshAdConsentInfoUseCase(repository: AdConsentRepository) =
        RefreshAdConsentInfoUseCase(repository)

    @Provides
    fun provideRequestAdConsentUseCase(gateway: AdConsentFormGateway) =
        RequestAdConsentUseCase(gateway)

    @Provides
    fun provideShowAdPrivacyOptionsUseCase(gateway: AdConsentFormGateway) =
        ShowAdPrivacyOptionsUseCase(gateway)

    @Provides
    fun provideObserveBannerAdUseCase(repository: AdRepository) =
        ObserveBannerAdUseCase(repository)

    @Provides
    fun provideLoadBannerAdUseCase(repository: AdRepository) = LoadBannerAdUseCase(repository)

    @Provides
    fun provideResolveLibraryBannerStateUseCase(canShowPlacement: CanShowPlacementUseCase) =
        ResolveLibraryBannerStateUseCase(canShowPlacement)
}
