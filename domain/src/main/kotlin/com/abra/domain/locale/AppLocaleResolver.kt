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
        return AppLocale.fromTag(normalized) ?: mapLanguageAndRegion(normalized)
    }

    private fun mapLanguageAndRegion(normalized: String): AppLocale? {
        val parts = normalized.split('-')
        val language = parts.firstOrNull()?.lowercase() ?: return null
        val region = parts.getOrNull(1)?.uppercase()
        return when (language) {
            "en" -> mapEnglish(region)
            "es" -> mapSpanish(region)
            "pt" -> mapPortuguese(region)
            else -> null
        }
    }

    private fun mapEnglish(region: String?): AppLocale =
        if (region == "GB" || region == "UK") AppLocale.EN_GB else AppLocale.EN_US

    private fun mapSpanish(region: String?): AppLocale =
        if (region == "ES") AppLocale.ES_ES else AppLocale.ES_419

    private fun mapPortuguese(region: String?): AppLocale =
        if (region == "PT") AppLocale.PT_PT else AppLocale.PT_BR
}
