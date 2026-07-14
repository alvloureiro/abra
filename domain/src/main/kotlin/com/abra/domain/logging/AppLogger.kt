package com.abra.domain.logging

interface AppLogger {
    fun log(
        level: LogLevel,
        tag: LogTag,
        message: String,
        attributes: LogAttributes = LogAttributes.EMPTY,
    )
}
