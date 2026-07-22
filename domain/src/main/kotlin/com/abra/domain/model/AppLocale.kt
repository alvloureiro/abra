package com.abra.domain.model

/**
 * Product UI locales supported in Phase 1 i18n.
 * Independent from TTS [LanguageOption].
 */
enum class AppLocale(
    val tag: String,
) {
    EN_US("en-US"),
    EN_GB("en-GB"),
    ES_ES("es-ES"),
    ES_419("es-419"),
    PT_BR("pt-BR"),
    PT_PT("pt-PT"),
    ;

    companion object {
        fun fromTag(tag: String?): AppLocale? =
            tag?.let { value -> entries.firstOrNull { it.tag.equals(value, ignoreCase = true) } }
    }
}

/**
 * User preference for app UI language: follow the device or an explicit [AppLocale].
 */
sealed interface AppLocalePreference {
    data object FollowSystem : AppLocalePreference

    data class Explicit(
        val locale: AppLocale,
    ) : AppLocalePreference
}
