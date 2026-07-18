package com.abra.domain.logging

enum class LoggingErrorCode {
    IMPORT_EXTRACTION_FAILED,
    IMPORT_UNSUPPORTED,
    IMPORT_OPEN_FAILED,
    PLAYBACK_TTS_ERROR,
    PLAYBACK_ENGINE_UNAVAILABLE,
    VOICES_LOAD_FAILED,
    AD_SHOW_FAILED,
    AD_LOAD_FAILED,
    /** Intentional non-fatal for Crashlytics validation (US-18). */
    VALIDATION_TEST,
}
