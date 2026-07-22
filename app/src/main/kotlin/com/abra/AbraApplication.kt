package com.abra

import android.app.Application
import com.abra.app.logging.AppLifecycleLogger
import com.abra.domain.logging.LogAttributes
import com.abra.locale.AppLocaleCoordinator
import com.abra.playback.PlaybackForegroundCoordinator
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class AbraApplication : Application() {
    @Inject lateinit var playbackForegroundCoordinator: PlaybackForegroundCoordinator

    @Inject lateinit var appLifecycleLogger: AppLifecycleLogger

    @Inject lateinit var appLocaleCoordinator: AppLocaleCoordinator

    override fun onCreate() {
        FirebaseApp.initializeApp(this)
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true
        super.onCreate()
        FirebaseCrashlytics.getInstance().setCustomKey(
            LogAttributes.Keys.APP_VERSION,
            BuildConfig.VERSION_NAME,
        )
        appLocaleCoordinator.start()
        appLifecycleLogger.start()
        playbackForegroundCoordinator.start()
    }
}
