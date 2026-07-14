package com.abra.data.logging

import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LoggingErrorCode
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseCrashReporter
    @Inject
    constructor() : CrashReporter {
        private val crashlytics: FirebaseCrashlytics
            get() = FirebaseCrashlytics.getInstance()

        override fun logBreadcrumb(
            event: String,
            attributes: LogAttributes,
        ) {
            crashlytics.log(formatEvent(event, attributes))
            applyAttributes(attributes)
        }

        override fun recordNonFatal(
            code: LoggingErrorCode,
            throwable: Throwable,
            attributes: LogAttributes,
        ) {
            applyAttributes(attributes)
            crashlytics.setCustomKey(LogAttributes.Keys.ERROR_CODE, code.name)
            crashlytics.recordException(NonFatalLoggingException(code, throwable))
        }

        override fun setCustomKey(
            key: String,
            value: String,
        ) {
            require(key in LogAttributes.ALLOWED_KEYS) {
                "Crashlytics custom key '$key' is not on the allowed list."
            }
            crashlytics.setCustomKey(key, value)
        }

        private fun applyAttributes(attributes: LogAttributes) {
            attributes.values.forEach { (key, value) ->
                crashlytics.setCustomKey(key, value)
            }
        }

        private fun formatEvent(
            event: String,
            attributes: LogAttributes,
        ): String {
            if (attributes.values.isEmpty()) return event
            val context =
                attributes.values.entries.joinToString(separator = " ") { (key, value) ->
                    "$key=$value"
                }
            return "$event | $context"
        }

        private class NonFatalLoggingException(
            code: LoggingErrorCode,
            cause: Throwable,
        ) : Exception("Non-fatal: ${code.name}", cause)
    }
