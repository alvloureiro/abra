package com.abra.domain.logging

/**
 * Safe structured context for logs and Crashlytics.
 *
 * Allowed keys: [ALLOWED_KEYS]. Forbidden: URIs, titles, paths, display names, free text.
 */
class LogAttributes private constructor(
    val values: Map<String, String>,
) {
    class Builder {
        private val values = linkedMapOf<String, String>()

        fun ebookId(id: String): Builder = put(Keys.EBOOK_ID, id)

        fun segmentIndex(index: Int): Builder = put(Keys.SEGMENT_INDEX, index.toString())

        fun voiceProfile(profile: String): Builder = put(Keys.VOICE_PROFILE, profile)

        fun placement(placement: String): Builder = put(Keys.PLACEMENT, placement)

        fun network(network: String): Builder = put(Keys.NETWORK, network)

        fun errorCode(code: LoggingErrorCode): Builder = put(Keys.ERROR_CODE, code.name)

        fun feature(tag: LogTag): Builder = put(Keys.FEATURE, tag.name)

        fun pageCount(count: Int): Builder = put(Keys.PAGE_COUNT, count.toString())

        fun segmentCount(count: Int): Builder = put(Keys.SEGMENT_COUNT, count.toString())

        fun languageCode(code: String): Builder = put(Keys.LANGUAGE_CODE, code)

        fun voiceCount(count: Int): Builder = put(Keys.VOICE_COUNT, count.toString())

        fun put(
            key: String,
            value: String,
        ): Builder {
            require(key in ALLOWED_KEYS) {
                "Log attribute key '$key' is not allowed. See .github/contributing-logging.md"
            }
            require(
                FORBIDDEN_KEY_SUBSTRINGS.none { forbidden ->
                    key.contains(forbidden, ignoreCase = true)
                },
            ) {
                "Log attribute key '$key' is forbidden."
            }
            require(!containsForbiddenValue(value)) {
                "Log attribute value for '$key' appears to contain forbidden content."
            }
            values[key] = value
            return this
        }

        fun build(): LogAttributes = LogAttributes(values.toMap())
    }

    companion object {
        val EMPTY = LogAttributes(emptyMap())

        val ALLOWED_KEYS: Set<String> =
            setOf(
                Keys.EBOOK_ID,
                Keys.SEGMENT_INDEX,
                Keys.VOICE_PROFILE,
                Keys.PLACEMENT,
                Keys.NETWORK,
                Keys.ERROR_CODE,
                Keys.FEATURE,
                Keys.PAGE_COUNT,
                Keys.SEGMENT_COUNT,
                Keys.LANGUAGE_CODE,
                Keys.VOICE_COUNT,
                Keys.APP_VERSION,
            )

        private val FORBIDDEN_KEY_SUBSTRINGS =
            setOf(
                "uri",
                "title",
                "path",
                "name",
                "url",
            )

        private val FORBIDDEN_VALUE_PATTERNS =
            listOf(
                Regex("^content://", RegexOption.IGNORE_CASE),
                Regex("^file://", RegexOption.IGNORE_CASE),
            )

        fun builder(): Builder = Builder()

        private fun containsForbiddenValue(value: String): Boolean =
            FORBIDDEN_VALUE_PATTERNS.any { it.containsMatchIn(value) }
    }

    object Keys {
        const val EBOOK_ID = "ebook_id"
        const val SEGMENT_INDEX = "segment_index"
        const val VOICE_PROFILE = "voice_profile"
        const val PLACEMENT = "placement"
        const val NETWORK = "network"
        const val ERROR_CODE = "error_code"
        const val FEATURE = "feature"
        const val PAGE_COUNT = "page_count"
        const val SEGMENT_COUNT = "segment_count"
        const val LANGUAGE_CODE = "language_code"
        const val VOICE_COUNT = "voice_count"
        const val APP_VERSION = "app_version"
    }
}
