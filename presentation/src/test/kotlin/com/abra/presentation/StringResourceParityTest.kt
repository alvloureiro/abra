package com.abra.presentation

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * FE-07-T6: every default `values` string key must exist in each shipped locale folder.
 */
class StringResourceParityTest {
    @Test
    fun localeFoldersMatchDefaultStringKeys() {
        val resRoot =
            File("src/main/res").takeIf { it.isDirectory }
                ?: File("../presentation/src/main/res")

        val defaultFile = File(resRoot, "values/strings.xml")
        assertTrue("Missing default strings at $defaultFile", defaultFile.isFile)

        val defaultKeys = stringKeys(defaultFile)
        assertTrue("Default strings.xml has no keys", defaultKeys.isNotEmpty())

        val localeDirs =
            listOf(
                "values-en-rGB",
                "values-es-rES",
                "values-b+es+419",
                "values-pt-rBR",
                "values-pt-rPT",
            )

        val mismatches = mutableListOf<String>()
        for (dir in localeDirs) {
            val localeFile = File(resRoot, "$dir/strings.xml")
            assertTrue("Missing $dir/strings.xml", localeFile.isFile)
            val localeKeys = stringKeys(localeFile)
            val missing = defaultKeys - localeKeys
            val extra = localeKeys - defaultKeys
            if (missing.isNotEmpty()) {
                mismatches += "$dir missing: ${missing.sorted().joinToString()}"
            }
            if (extra.isNotEmpty()) {
                mismatches += "$dir extra: ${extra.sorted().joinToString()}"
            }
        }

        assertEquals(
            "String key parity failed:\n${mismatches.joinToString("\n")}",
            emptyList<String>(),
            mismatches,
        )
    }

    private fun stringKeys(file: File): Set<String> {
        val stringPattern = Regex("""<string\s+name="([^"]+)"""")
        val pluralPattern = Regex("""<plurals\s+name="([^"]+)"""")
        val text = file.readText()
        return (
            stringPattern.findAll(text).map { it.groupValues[1] } +
                pluralPattern.findAll(text).map { it.groupValues[1] }
        ).toSet()
    }
}
