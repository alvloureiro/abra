package com.abra.data.logging

import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LoggingEnvironment
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidLogcatSinkTest {
    @Test
    fun releaseLikeEnvironment_suppressesVerboseAndDebug() {
        val sink = AndroidLogcatSink(ReleaseLikeEnvironment())

        assertFalse(sink.isLevelLoggable(LogLevel.VERBOSE))
        assertFalse(sink.isLevelLoggable(LogLevel.DEBUG))
        assertTrue(sink.isLevelLoggable(LogLevel.INFO))
        assertTrue(sink.isLevelLoggable(LogLevel.ERROR))
    }

    @Test
    fun debugEnvironment_allowsVerboseAndDebug() {
        val sink = AndroidLogcatSink(DebugEnvironment())

        assertTrue(sink.isLevelLoggable(LogLevel.VERBOSE))
        assertTrue(sink.isLevelLoggable(LogLevel.DEBUG))
    }

    private class ReleaseLikeEnvironment : LoggingEnvironment {
        override val isVerboseLoggable: Boolean = false

        override val isDebugLoggable: Boolean = false
    }

    private class DebugEnvironment : LoggingEnvironment {
        override val isVerboseLoggable: Boolean = true

        override val isDebugLoggable: Boolean = true
    }
}
