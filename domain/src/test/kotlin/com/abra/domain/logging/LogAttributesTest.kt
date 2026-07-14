package com.abra.domain.logging

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LogAttributesTest {
    @Test
    fun builder_allowsSafeKeys() {
        val attributes =
            LogAttributes.builder()
                .ebookId("ebook-123")
                .segmentIndex(4)
                .errorCode(LoggingErrorCode.IMPORT_OPEN_FAILED)
                .build()

        assertEquals("ebook-123", attributes.values[LogAttributes.Keys.EBOOK_ID])
        assertEquals("4", attributes.values[LogAttributes.Keys.SEGMENT_INDEX])
        assertEquals("IMPORT_OPEN_FAILED", attributes.values[LogAttributes.Keys.ERROR_CODE])
    }

    @Test
    fun builder_rejectsUriValues() {
        assertThrows(IllegalArgumentException::class.java) {
            LogAttributes.builder()
                .put(LogAttributes.Keys.EBOOK_ID, "content://user/path")
                .build()
        }
    }

    @Test
    fun builder_rejectsUnknownKeys() {
        assertThrows(IllegalArgumentException::class.java) {
            LogAttributes.builder()
                .put("book_title", "My Book")
                .build()
        }
    }
}
