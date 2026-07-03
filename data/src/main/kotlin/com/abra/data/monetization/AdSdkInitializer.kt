package com.abra.data.monetization

import android.content.Context
import com.abra.domain.monetization.model.AdUnitConfig
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@Singleton
class AdSdkInitializer
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val config: AdUnitConfig,
    ) {
        private val initialized = AtomicBoolean(false)

        suspend fun ensureInitialized() {
            if (initialized.get()) return
            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { continuation ->
                    MobileAds.initialize(context) {
                        initialized.set(true)
                        if (continuation.isActive) {
                            continuation.resume(Unit)
                        }
                    }
                }
            }
        }
    }
