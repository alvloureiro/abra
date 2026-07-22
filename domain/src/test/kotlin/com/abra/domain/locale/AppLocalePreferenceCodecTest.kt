package com.abra.domain.locale

import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference
import org.junit.Assert.assertEquals
import org.junit.Test

class AppLocalePreferenceCodecTest {
    @Test
    fun encodeDecodeFollowSystem() {
        val encoded = AppLocalePreferenceCodec.encode(AppLocalePreference.FollowSystem)
        assertEquals(AppLocalePreferenceCodec.FOLLOW_SYSTEM, encoded)
        assertEquals(AppLocalePreference.FollowSystem, AppLocalePreferenceCodec.decode(encoded))
    }

    @Test
    fun encodeDecodeExplicitLocales() {
        AppLocale.entries.forEach { locale ->
            val preference = AppLocalePreference.Explicit(locale)
            val encoded = AppLocalePreferenceCodec.encode(preference)
            assertEquals(locale.tag, encoded)
            assertEquals(preference, AppLocalePreferenceCodec.decode(encoded))
        }
    }

    @Test
    fun decodeNullOrBlankIsFollowSystem() {
        assertEquals(AppLocalePreference.FollowSystem, AppLocalePreferenceCodec.decode(null))
        assertEquals(AppLocalePreference.FollowSystem, AppLocalePreferenceCodec.decode(""))
        assertEquals(AppLocalePreference.FollowSystem, AppLocalePreferenceCodec.decode("   "))
    }

    @Test
    fun decodeUnknownTagFallsBackToFollowSystem() {
        assertEquals(
            AppLocalePreference.FollowSystem,
            AppLocalePreferenceCodec.decode("zz-ZZ"),
        )
    }
}
