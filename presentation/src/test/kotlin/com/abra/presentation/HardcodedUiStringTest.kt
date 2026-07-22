package com.abra.presentation

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lightweight guard (FE-05-T4): critical Compose screens should not reintroduce
 * hardcoded [Text("…")] / contentDescription = "…" user-facing English.
 */
class HardcodedUiStringTest {
    @Test
    fun criticalScreensAvoidHardcodedTextAndContentDescriptions() {
        val presentationRoot =
            File("src/main/kotlin/com/abra/presentation").takeIf { it.isDirectory }
                ?: File("../presentation/src/main/kotlin/com/abra/presentation")

        val criticalRelativePaths =
            listOf(
                "ui/AbraApp.kt",
                "library/LibraryScreen.kt",
                "reader/ReaderScreen.kt",
                "player/MiniPlayerBar.kt",
                "settings/SettingsScreen.kt",
                "settings/OpenSourceLicensesScreen.kt",
            )

        val textLiteral = Regex("""Text\s*\(\s*"""")
        val contentDescriptionLiteral = Regex("""contentDescription\s*=\s*"""")

        val offenders = mutableListOf<String>()
        for (relative in criticalRelativePaths) {
            val file = File(presentationRoot, relative)
            assertTrue("Missing $relative under $presentationRoot", file.isFile)
            val source = file.readText()
            if (textLiteral.containsMatchIn(source)) {
                offenders += "$relative: Text(\"…\")"
            }
            if (contentDescriptionLiteral.containsMatchIn(source)) {
                offenders += "$relative: contentDescription = \"…\""
            }
        }

        assertTrue(
            "Hardcoded UI literals found:\n${offenders.joinToString("\n")}",
            offenders.isEmpty(),
        )
    }
}
