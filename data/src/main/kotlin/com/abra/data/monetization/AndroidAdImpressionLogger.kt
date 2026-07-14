package com.abra.data.monetization

import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.monetization.model.AdImpressionEvent
import com.abra.domain.monetization.repository.AdImpressionLogger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAdImpressionLogger
    @Inject
    constructor(
        private val appLogger: AppLogger,
        private val crashReporter: CrashReporter,
    ) : AdImpressionLogger {
        override fun logImpression(event: AdImpressionEvent) {
            val attributes =
                LogAttributes.builder()
                    .placement(event.placement.name)
                    .network(event.networkId.name)
                    .feature(LogTag.MONETIZATION)
                    .build()
            appLogger.log(LogLevel.INFO, LogTag.MONETIZATION, "ad_impression", attributes)
            crashReporter.logBreadcrumb("ad_impression", attributes)
        }
    }
