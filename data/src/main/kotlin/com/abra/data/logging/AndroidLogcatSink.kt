package com.abra.data.logging

import android.util.Log
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingEnvironment
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidLogcatSink
    @Inject
    constructor(
        private val loggingEnvironment: LoggingEnvironment,
    ) {
        fun write(
            level: LogLevel,
            tag: LogTag,
            message: String,
            attributes: LogAttributes,
        ) {
            if (!isLevelLoggable(level)) return

            val formatted = formatMessage(message, attributes)
            val androidTag = tag.toAndroidTag()
            when (level) {
                LogLevel.VERBOSE -> Log.v(androidTag, formatted)
                LogLevel.DEBUG -> Log.d(androidTag, formatted)
                LogLevel.INFO -> Log.i(androidTag, formatted)
                LogLevel.WARN -> Log.w(androidTag, formatted)
                LogLevel.ERROR -> Log.e(androidTag, formatted)
            }
        }

        internal fun isLevelLoggable(level: LogLevel): Boolean =
            when (level) {
                LogLevel.VERBOSE -> loggingEnvironment.isVerboseLoggable
                LogLevel.DEBUG -> loggingEnvironment.isDebugLoggable
                LogLevel.INFO,
                LogLevel.WARN,
                LogLevel.ERROR,
                -> true
            }

        private fun formatMessage(
            message: String,
            attributes: LogAttributes,
        ): String {
            if (attributes.values.isEmpty()) return message
            val context =
                attributes.values.entries.joinToString(separator = " ") { (key, value) ->
                    "$key=$value"
                }
            return "$message | $context"
        }

        private fun LogTag.toAndroidTag(): String =
            "Abra${name.lowercase().replaceFirstChar { character -> character.titlecase() }}"
    }
