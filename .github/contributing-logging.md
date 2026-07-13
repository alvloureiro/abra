# Logging & Crashlytics — Contributor Guide

## Firebase setup (local)

1. Create or open the Firebase project for Abra (`com.abra`).
2. Enable **Crashlytics** in the Firebase console (Build → Crashlytics).
3. Download `google-services.json` from Project settings → Your apps → Android.
4. Copy it to **`app/google-services.json`** (not the repo root).

`google-services.json` is **gitignored** — do not commit it. Use `google-services.json.example` as a template.

### Is the JSON file enough?

Yes for client SDK wiring. The downloaded file does not need manual edits if `package_name` is `com.abra`. Also enable Crashlytics in the console and (for release) upload ProGuard mapping files.

### Open-source repo note

Google treats the Android client API key as restricted by package name and signing certificate, not as a server secret. Many teams still **gitignore** the file to reduce noise and abuse surface. CI should inject the file from a secret or use a dedicated Firebase project for CI.

## Safe log fields

| Allowed | Forbidden |
|---------|-----------|
| `ebook_id` (internal UUID) | Book title, file name |
| `segment_index` | `source_uri`, file paths |
| `voice_profile` (enum name) | Voice display names |
| `placement`, `network` (enum names) | Ad unit IDs with user context |
| `error_code` (`LoggingErrorCode`) | Free text with user content |
| `feature` (`LogTag`) | |

Use `LogAttributes.builder()` in `:domain` — forbidden keys throw at build time.

## Usage

Inject `AppLogger` or `CrashReporter` from `:domain`. Never use `android.util.Log` or Firebase APIs outside `com.abra.data.logging`.

```kotlin
logger.log(LogLevel.INFO, LogTag.IMPORT, "extraction_started") {
    ebookId(ebookId)
}

crashReporter.logBreadcrumb("import_started") {
    ebookId(ebookId)
}

crashReporter.recordNonFatal(LoggingErrorCode.IMPORT_EXTRACTION_FAILED, error) {
    ebookId(ebookId)
}
```

## Levels

| Level | Debug build | Release build |
|-------|-------------|---------------|
| VERBOSE / DEBUG | Logcat | Suppressed |
| INFO / WARN / ERROR | Logcat | Logcat (+ remote for errors via Crashlytics) |
