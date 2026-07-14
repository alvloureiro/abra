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
appLogger.log(
    LogLevel.INFO,
    LogTag.IMPORT,
    "extraction_started",
    LogAttributes.builder()
        .ebookId(ebookId)
        .feature(LogTag.IMPORT)
        .build(),
)

crashReporter.logBreadcrumb(
    "import_started",
    LogAttributes.builder()
        .ebookId(ebookId)
        .feature(LogTag.IMPORT)
        .build(),
)

crashReporter.recordNonFatal(
    LoggingErrorCode.IMPORT_EXTRACTION_FAILED,
    error,
    LogAttributes.builder()
        .ebookId(ebookId)
        .feature(LogTag.IMPORT)
        .build(),
)
```

## Breadcrumbs vs non-fatal

| Use | When |
|-----|------|
| `logBreadcrumb` | Significant user journey steps (import start, playback state, voice change, ad impression) |
| `recordNonFatal` | Caught exceptions or handled failures that should appear in Crashlytics dashboards |
| `appLogger.log` | Local Logcat diagnosis; always pair ERROR with non-fatal for production signal |

Instrument in `:data` repositories/engines first; use ViewModels only for UI-boundary failures without a lower-layer hook.

## Architecture enforcement

ArchUnit tests fail if `android.util.Log` is used outside `com.abra.data.logging` or anywhere in `:presentation`.

## Levels

| Level | Debug build | Release build |
|-------|-------------|---------------|
| VERBOSE / DEBUG | Logcat | Suppressed |
| INFO / WARN / ERROR | Logcat | Logcat (+ remote for errors via Crashlytics) |

## Release checklist — readable Crashlytics stack traces (US-06)

Release builds are minified (`isMinifyEnabled = true`), so Crashlytics needs the ProGuard/R8 mapping file to
deobfuscate stack traces. This is automated end-to-end; nothing manual is required per release, but verify:

1. `.github/workflows/release.yml` configures `app/google-services.json` from the `GOOGLE_SERVICES_JSON` secret
   before any Gradle task runs. The Crashlytics Gradle plugin fails the build if this file is missing.
2. The release job runs `./gradlew bundleRelease uploadCrashlyticsMappingFileRelease`, which builds the AAB and
   uploads `app/build/outputs/mapping/release/mapping.txt` to Crashlytics — no service account or extra secret
   needed; the plugin authenticates using the app identity from `google-services.json` (`google-services` plugin
   must be applied **before** `firebase-crashlytics` in `app/build.gradle.kts`, which it already is).
3. The workflow also uploads `mapping.txt` as a `app-release-mapping` build artifact for manual re-upload via
   `firebase crashlytics:mapping:upload` if a hotfix ever needs it.
4. After publishing to an internal testing track, trigger a test crash and confirm the Crashlytics console shows
   deobfuscated class/method names for that version code (US-18 manual validation).
