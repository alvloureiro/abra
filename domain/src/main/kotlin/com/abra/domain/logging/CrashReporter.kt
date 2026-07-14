package com.abra.domain.logging

interface CrashReporter {
    fun logBreadcrumb(
        event: String,
        attributes: LogAttributes = LogAttributes.EMPTY,
    )

    fun recordNonFatal(
        code: LoggingErrorCode,
        throwable: Throwable,
        attributes: LogAttributes = LogAttributes.EMPTY,
    )

    fun setCustomKey(
        key: String,
        value: String,
    )
}
