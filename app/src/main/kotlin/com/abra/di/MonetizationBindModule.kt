package com.abra.di

import com.abra.data.monetization.AndroidAdImpressionLogger
import com.abra.data.monetization.admob.AdMobAdRepository
import com.abra.data.monetization.BannerAdViewProvider
import com.abra.data.monetization.consent.UmpAdConsentRepository
import com.abra.data.monetization.prefs.DataStoreAdPreferencesRepository
import com.abra.domain.monetization.repository.AdConsentFormGateway
import com.abra.domain.monetization.repository.AdConsentRepository
import com.abra.domain.monetization.repository.AdImpressionLogger
import com.abra.domain.monetization.repository.AdPreferencesRepository
import com.abra.domain.monetization.repository.AdRepository
import com.abra.monetization.AdMobBannerCompositor
import com.abra.presentation.monetization.BannerAdCompositor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MonetizationBindModule {
    @Binds
    @Singleton
    abstract fun bindAdConsentRepository(impl: UmpAdConsentRepository): AdConsentRepository

    @Binds
    @Singleton
    abstract fun bindAdConsentFormGateway(impl: UmpAdConsentRepository): AdConsentFormGateway

    @Binds
    @Singleton
    abstract fun bindAdRepository(impl: AdMobAdRepository): AdRepository

    @Binds
    @Singleton
    abstract fun bindBannerAdViewProvider(impl: AdMobAdRepository): BannerAdViewProvider

    @Binds
    @Singleton
    abstract fun bindAdPreferencesRepository(
        impl: DataStoreAdPreferencesRepository,
    ): AdPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindAdImpressionLogger(impl: AndroidAdImpressionLogger): AdImpressionLogger

    @Binds
    @Singleton
    abstract fun bindBannerAdCompositor(impl: AdMobBannerCompositor): BannerAdCompositor
}
