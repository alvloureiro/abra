package com.abra.app.logging

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLifecycleLogger
    @Inject
    constructor(
        private val appLogger: AppLogger,
    ) : DefaultLifecycleObserver {
        fun start() {
            ProcessLifecycleOwner.get().lifecycle.addObserver(this)
            appLogger.log(
                level = LogLevel.INFO,
                tag = LogTag.LIFECYCLE,
                message = "app_process_started",
            )
        }

        override fun onStart(owner: LifecycleOwner) {
            appLogger.log(
                level = LogLevel.INFO,
                tag = LogTag.LIFECYCLE,
                message = "app_foreground",
            )
        }

        override fun onStop(owner: LifecycleOwner) {
            appLogger.log(
                level = LogLevel.INFO,
                tag = LogTag.LIFECYCLE,
                message = "app_background",
            )
        }
    }
