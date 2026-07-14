package com.abra.di

import com.abra.app.logging.BuildConfigLoggingEnvironment
import com.abra.data.logging.DefaultAppLogger
import com.abra.data.logging.FirebaseCrashReporter
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LoggingEnvironment
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggingBindModule {
    @Binds
    @Singleton
    abstract fun bindAppLogger(impl: DefaultAppLogger): AppLogger

    @Binds
    @Singleton
    abstract fun bindCrashReporter(impl: FirebaseCrashReporter): CrashReporter

    @Binds
    @Singleton
    abstract fun bindLoggingEnvironment(
        impl: BuildConfigLoggingEnvironment,
    ): LoggingEnvironment
}
