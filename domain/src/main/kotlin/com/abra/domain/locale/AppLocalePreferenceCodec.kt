package com.abra.domain.locale

import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference

/**
 * Persistable encoding for [AppLocalePreference] (DataStore string value).
 */
object AppLocalePreferenceCodec {
    const val FOLLOW_SYSTEM = "follow_system"

    fun encode(preference: AppLocalePreference): String =
        when (preference) {
            AppLocalePreference.FollowSystem -> FOLLOW_SYSTEM
            is AppLocalePreference.Explicit -> preference.locale.tag
        }

    fun decode(stored: String?): AppLocalePreference {
        if (stored.isNullOrBlank() || stored == FOLLOW_SYSTEM) {
            return AppLocalePreference.FollowSystem
        }
        val locale = AppLocale.fromTag(stored) ?: return AppLocalePreference.FollowSystem
        return AppLocalePreference.Explicit(locale)
    }
}
