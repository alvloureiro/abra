package com.abra.domain.locale

import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference

/**
 * Pure resolution of effective UI [AppLocale] from preference + system language tags (BCP-47).
 */
object AppLocaleResolver {
    fun resolve(
        preference: AppLocalePreference,
        systemLanguageTags: List<String>,
    ): AppLocale =
        when (preference) {
            AppLocalePreference.FollowSystem ->
                systemLanguageTags.firstNotNullOfOrNull { mapSystemTag(it) } ?: AppLocale.EN_US
            is AppLocalePreference.Explicit -> preference.locale
        }

    /**
     * Maps a single system language tag to a product locale, or null if unsupported.
     * Examples: `es-MX` / `es-AR` → [AppLocale.ES_419], `es-ES` → [AppLocale.ES_ES].
     */
    fun mapSystemTag(tag: String): AppLocale? {
        val normalized = tag.trim().replace('_', '-')
        if (normalized.isEmpty()) return null

        AppLocale.fromTag(normalized)?.let { return it }

        val parts = normalized.split('-')
        val language = parts.firstOrNull()?.lowercase() ?: return null
        val region = parts.getOrNull(1)?.uppercase()

        return when (language) {
            "en" ->
                when (region) {
                    "GB", "UK" -> AppLocale.EN_GB
                    else -> AppLocale.EN_US
                }
            "es" ->
                when (region) {
                    "ES" -> AppLocale.ES_ES
                    "419" -> AppLocale.ES_419
                    null -> AppLocale.ES_419
                    else -> AppLocale.ES_419
                }
            "pt" ->
                when (region) {
                    "PT" -> AppLocale.PT_PT
                    "BR" -> AppLocale.PT_BR
                    null -> AppLocale.PT_BR
                    else -> AppLocale.PT_BR
                }
            else -> null
        }
    }
}
