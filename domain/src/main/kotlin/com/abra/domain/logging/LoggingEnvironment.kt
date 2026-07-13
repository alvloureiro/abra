package com.abra.domain.logging

interface LoggingEnvironment {
    val isVerboseLoggable: Boolean

    val isDebugLoggable: Boolean
}
