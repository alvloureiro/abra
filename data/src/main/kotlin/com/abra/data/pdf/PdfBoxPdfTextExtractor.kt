package com.abra.data.pdf

import android.content.Context
import androidx.core.net.toUri
import com.abra.domain.logging.AppLogger
import com.abra.domain.logging.CrashReporter
import com.abra.domain.logging.LogAttributes
import com.abra.domain.logging.LogLevel
import com.abra.domain.logging.LogTag
import com.abra.domain.logging.LoggingErrorCode
import com.abra.domain.model.ListeningSegment
import com.abra.domain.model.PdfExtractionResult
import com.abra.domain.repository.PdfTextExtractor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PdfBoxPdfTextExtractor
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val appLogger: AppLogger,
        private val crashReporter: CrashReporter,
    ) : PdfTextExtractor {
    override suspend fun extract(
        ebookId: String,
        sourceUri: String,
    ): PdfExtractionResult =
        withContext(Dispatchers.IO) {
            val attributes =
                LogAttributes.builder()
                    .ebookId(ebookId)
                    .feature(LogTag.IMPORT)
                    .build()
            appLogger.log(LogLevel.INFO, LogTag.IMPORT, "extraction_started", attributes)
            crashReporter.logBreadcrumb("import_extraction_started", attributes)

            runCatching {
                PDFBoxResourceLoader.init(context.applicationContext)
                val uri = sourceUri.toUri()
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    PDDocument.load(stream).use { document ->
                        if (document.isEncrypted) {
                            val result =
                                PdfExtractionResult.Unsupported(
                                    reason = "Encrypted PDFs are not supported.",
                                    pageCount = document.numberOfPages,
                                )
                            logUnsupported(ebookId, result)
                            return@withContext result
                        }

                        val segments = extractSegments(ebookId, document)
                        if (segments.isEmpty()) {
                            val result =
                                PdfExtractionResult.Unsupported(
                                    reason = NO_SELECTABLE_TEXT_REASON,
                                    pageCount = document.numberOfPages,
                                )
                            logUnsupported(ebookId, result)
                            result
                        } else {
                            val result =
                                PdfExtractionResult.Success(
                                    segments = segments,
                                    pageCount = document.numberOfPages,
                                )
                            logSuccess(ebookId, result)
                            result
                        }
                    }
                } ?: return@withContext PdfExtractionResult.Failure(
                    "Unable to open PDF file.",
                ).also { logOpenFailure(ebookId, it) }
            }.getOrElse { error ->
                PdfExtractionResult.Failure(error.message ?: "PDF extraction failed.")
                    .also { logExtractionFailure(ebookId, error) }
            }
        }

    private fun logSuccess(
        ebookId: String,
        result: PdfExtractionResult.Success,
    ) {
        val attributes =
            LogAttributes.builder()
                .ebookId(ebookId)
                .feature(LogTag.IMPORT)
                .pageCount(result.pageCount)
                .segmentCount(result.segments.size)
                .build()
        appLogger.log(LogLevel.INFO, LogTag.IMPORT, "extraction_succeeded", attributes)
        crashReporter.logBreadcrumb("import_extraction_succeeded", attributes)
    }

    private fun logUnsupported(
        ebookId: String,
        result: PdfExtractionResult.Unsupported,
    ) {
        val attributes =
            LogAttributes.builder()
                .ebookId(ebookId)
                .feature(LogTag.IMPORT)
                .errorCode(LoggingErrorCode.IMPORT_UNSUPPORTED)
                .pageCount(result.pageCount)
                .build()
        appLogger.log(LogLevel.WARN, LogTag.IMPORT, "extraction_unsupported", attributes)
        crashReporter.logBreadcrumb("import_extraction_unsupported", attributes)
    }

    private fun logOpenFailure(
        ebookId: String,
        result: PdfExtractionResult.Failure,
    ) {
        val attributes =
            LogAttributes.builder()
                .ebookId(ebookId)
                .feature(LogTag.IMPORT)
                .errorCode(LoggingErrorCode.IMPORT_OPEN_FAILED)
                .build()
        appLogger.log(LogLevel.ERROR, LogTag.IMPORT, "extraction_open_failed", attributes)
        crashReporter.recordNonFatal(
            LoggingErrorCode.IMPORT_OPEN_FAILED,
            IllegalStateException(result.message),
            attributes,
        )
    }

    private fun logExtractionFailure(
        ebookId: String,
        error: Throwable,
    ) {
        val attributes =
            LogAttributes.builder()
                .ebookId(ebookId)
                .feature(LogTag.IMPORT)
                .errorCode(LoggingErrorCode.IMPORT_EXTRACTION_FAILED)
                .build()
        appLogger.log(LogLevel.ERROR, LogTag.IMPORT, "extraction_failed", attributes)
        crashReporter.recordNonFatal(
            LoggingErrorCode.IMPORT_EXTRACTION_FAILED,
            error,
            attributes,
        )
    }

    private fun extractSegments(
        ebookId: String,
        document: PDDocument,
    ): List<ListeningSegment> {
        val stripper = PDFTextStripper()
        var segmentIndex = 0
        val segments = mutableListOf<ListeningSegment>()

        for (pageNumber in 1..document.numberOfPages) {
            stripper.startPage = pageNumber
            stripper.endPage = pageNumber
            val pageText = stripper.getText(document).cleanText()
            pageText.toListeningChunks().forEach { chunk ->
                segments +=
                    ListeningSegment(
                        ebookId = ebookId,
                        index = segmentIndex,
                        pageNumber = pageNumber,
                        text = chunk,
                    )
                segmentIndex += 1
            }
        }

        return segments
    }

    private fun String.cleanText(): String =
        replace(Regex("[\\t ]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()

    private fun String.toListeningChunks(): List<String> {
        if (isBlank()) return emptyList()
        return split(Regex("\\n\\s*\\n"))
            .flatMap { paragraph ->
                paragraph
                    .trim()
                    .split(Regex("(?<=[.!?])\\s+(?=[A-Z0-9])"))
            }.map { it.trim() }
            .filter { it.length >= MIN_SEGMENT_LENGTH }
    }

    private companion object {
        const val MIN_SEGMENT_LENGTH = 12
        const val NO_SELECTABLE_TEXT_REASON =
            "No selectable text was found. Scanned PDFs require OCR, which is not supported."
    }
}
