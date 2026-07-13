package com.abra.data.logging

import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultAppLogger
    @Inject
    constructor(
        private val logcatSink: AndroidLogcatSink,
    ) : AppLogger {
        override fun log(
            level: LogLevel,
            tag: LogTag,
            message: String,
            attributes: LogAttributes,
        ) {
            logcatSink.write(level, tag, message, attributes)
        }
    }
