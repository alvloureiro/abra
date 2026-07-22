package com.abra.domain.locale

import com.abra.domain.model.AppLocale
import com.abra.domain.model.AppLocalePreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppLocaleResolverTest {
    @Test
    fun resolveFollowSystemUsesFirstMappedTag() {
        val effective =
            AppLocaleResolver.resolve(
                AppLocalePreference.FollowSystem,
                listOf("fr-FR", "pt-PT", "en-US"),
            )
        assertEquals(AppLocale.PT_PT, effective)
    }

    @Test
    fun resolveFollowSystemFallsBackToEnUsWhenUnsupported() {
        val effective =
            AppLocaleResolver.resolve(
                AppLocalePreference.FollowSystem,
                listOf("fr-FR", "de-DE"),
            )
        assertEquals(AppLocale.EN_US, effective)
    }

    @Test
    fun resolveExplicitIgnoresSystemTags() {
        val effective =
            AppLocaleResolver.resolve(
                AppLocalePreference.Explicit(AppLocale.ES_ES),
                listOf("pt-BR"),
            )
        assertEquals(AppLocale.ES_ES, effective)
    }

    @Test
    fun mapSystemTagSpanishSpain() {
        assertEquals(AppLocale.ES_ES, AppLocaleResolver.mapSystemTag("es-ES"))
    }

    @Test
    fun mapSystemTagSpanishLatamRegions() {
        assertEquals(AppLocale.ES_419, AppLocaleResolver.mapSystemTag("es-MX"))
        assertEquals(AppLocale.ES_419, AppLocaleResolver.mapSystemTag("es-AR"))
        assertEquals(AppLocale.ES_419, AppLocaleResolver.mapSystemTag("es-419"))
        assertEquals(AppLocale.ES_419, AppLocaleResolver.mapSystemTag("es"))
    }

    @Test
    fun mapSystemTagPortugueseVariants() {
        assertEquals(AppLocale.PT_BR, AppLocaleResolver.mapSystemTag("pt-BR"))
        assertEquals(AppLocale.PT_PT, AppLocaleResolver.mapSystemTag("pt-PT"))
        assertEquals(AppLocale.PT_BR, AppLocaleResolver.mapSystemTag("pt"))
    }

    @Test
    fun mapSystemTagEnglishVariants() {
        assertEquals(AppLocale.EN_US, AppLocaleResolver.mapSystemTag("en-US"))
        assertEquals(AppLocale.EN_GB, AppLocaleResolver.mapSystemTag("en-GB"))
        assertEquals(AppLocale.EN_GB, AppLocaleResolver.mapSystemTag("en-UK"))
        assertEquals(AppLocale.EN_US, AppLocaleResolver.mapSystemTag("en"))
    }

    @Test
    fun mapSystemTagUnsupportedReturnsNull() {
        assertNull(AppLocaleResolver.mapSystemTag("ja-JP"))
        assertNull(AppLocaleResolver.mapSystemTag(""))
    }
}
