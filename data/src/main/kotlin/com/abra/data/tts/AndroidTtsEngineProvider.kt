package com.abra.data.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingErrorCode
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class AndroidTtsEngineProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val crashReporter: CrashReporter,
    ) {
    private val initMutex = Mutex()
    private var textToSpeech: TextToSpeech? = null

    suspend fun getEngine(): TextToSpeech {
        textToSpeech?.let { return it }
        return initMutex.withLock {
            textToSpeech ?: createTextToSpeech().also { textToSpeech = it }
        }
    }

    private suspend fun createTextToSpeech(): TextToSpeech =
        suspendCancellableCoroutine { continuation ->
            var engine: TextToSpeech? = null
            engine =
                TextToSpeech(context.applicationContext) { status ->
                    val initializedEngine = engine
                    if (status == TextToSpeech.SUCCESS && initializedEngine != null) {
                        continuation.resume(initializedEngine)
                    } else {
                        val error =
                            IllegalStateException("Android TextToSpeech is not available.")
                        crashReporter.recordNonFatal(
                            LoggingErrorCode.PLAYBACK_ENGINE_UNAVAILABLE,
                            error,
                            LogAttributes.builder()
                                .feature(LogTag.PLAYBACK)
                                .build(),
                        )
                        continuation.resumeWithException(error)
                    }
                }
            continuation.invokeOnCancellation {
                engine?.shutdown()
            }
        }
}
