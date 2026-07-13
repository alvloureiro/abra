package com.abra.app.logging

import com.abra.BuildConfig
import com.abra.domain.logging.LoggingEnvironment
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildConfigLoggingEnvironment
    @Inject
    constructor() : LoggingEnvironment {
        override val isVerboseLoggable: Boolean = BuildConfig.DEBUG

        override val isDebugLoggable: Boolean = BuildConfig.DEBUG
    }
