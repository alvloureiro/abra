package com.abra.di

import com.abra.BuildConfig
import com.abra.domain.monetization.model.AdUnitConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MonetizationModule {
    @Provides
    @Singleton
    fun provideAdUnitConfig(): AdUnitConfig =
        AdUnitConfig(
            appId = BuildConfig.ADMOB_APP_ID,
            libraryBannerUnitId = BuildConfig.ADMOB_BANNER_UNIT_ID,
            sessionEndInterstitialUnitId = BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID,
            useTestAds = BuildConfig.USE_TEST_ADS,
        )
}
