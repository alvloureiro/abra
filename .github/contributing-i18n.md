# Internationalization (i18n) — Release Quality Guide

Phase 1 ships **six UI locales**. UI language (`AppLocale`) is independent of TTS
**Speech language** in Voice Settings — do not treat them as the same preference.

| Product locale | Resource folder | Notes |
|----------------|-----------------|-------|
| English (US) — default / fallback | `presentation/src/main/res/values/` | Default `values` = en-US |
| English (UK) | `values-en-rGB/` | Spelling/punctuation variants |
| Spanish (Spain) | `values-es-rES/` | Peninsular wording |
| Spanish (Latin America) | `values-b+es+419/` | LATAM wording |
| Portuguese (Brazil) | `values-pt-rBR/` | Brazilian Portuguese |
| Portuguese (Portugal) | `values-pt-rPT/` | European Portuguese |

**Automation:** `StringResourceParityTest` fails if any locale folder is missing a
default `values` key. Run:

```bash
./gradlew :presentation:testDebugUnitTest --tests com.abra.presentation.StringResourceParityTest
```

Also keep `HardcodedUiStringTest` green when touching critical Compose screens.

---

## Translation review checklist (US-12)

Use this **every time** new or changed user-facing strings land, before wide release.
Sign-off may be the release owner for EN-US/EN-GB when no separate reviewer is available;
**es-ES vs es-419** and **pt-BR vs pt-PT** need a competent reviewer for that variant
(native or near-native).

### Shared checks (all locales)

- [ ] Every key in `values/strings.xml` exists in the locale folder (parity test green)
- [ ] No leftover English on non-English locales for user-visible copy
- [ ] Format args preserved (`%1$s`, `%1$d`, `%2$d`, …) and in a natural order for the language
- [ ] Ampersands / XML entities correct (`&amp;` where needed)
- [ ] Tone matches product: clear, calm, short — not marketing-heavy
- [ ] Accessibility `contentDescription` strings (keys ending `_cd`) sound natural when spoken
- [ ] **App language** vs **Speech language** wording stays distinct in Settings
- [ ] Errors, empty states, and loading copy are fully localized (US-11)

### Regional appropriateness

| Pair | Watch for |
|------|-----------|
| **en-US vs en-GB** | Spelling (`licenses` / `licences`), hyphenation (`ebook` / `e-book`), UK phrasing where natural |
| **es-ES vs es-419** | *Ajustes* vs *Configuración*; *Añadir* vs *Agregar*; *Gestionar* vs *Administrar*; *hacia delante* vs *hacia adelante*; avoid mixing Peninsular and LATAM in one file |
| **pt-BR vs pt-PT** | *Configurações* vs *Definições*; gerund (*Importando*) vs progressive (*A importar*); *arquivo* vs *ficheiro*; *você/seu* vs *o/a seu/sua* formality |

### Per-locale sign-off

Record reviewer + date when copy is ready for a release candidate. Leave blank until reviewed.

| Locale | Completeness | Tone | Regional fit | Reviewer | Date | Notes |
|--------|--------------|------|--------------|----------|------|-------|
| en-US (default) | ☐ | ☐ | ☐ | | | |
| en-GB | ☐ | ☐ | ☐ | | | |
| es-ES | ☐ | ☐ | ☐ | | | |
| es-419 | ☐ | ☐ | ☐ | | | |
| pt-BR | ☐ | ☐ | ☐ | | | |
| pt-PT | ☐ | ☐ | ☐ | | | |

**Go / no-go (translation):** any unchecked regional pair for a locale that ships → **block that locale** or the release until fixed or explicitly deferred in release notes.

---

## Per-locale QA matrix (US-13)

Pass = **fully localized UI for that locale + no crash**. Fail blocks the locale or the
release per go/no-go below.

### How to set locale under test

1. **Explicit override:** Settings → **App language** → choose the locale → confirm UI refreshes (activity recreate).
2. **Follow system:** Settings → **App language** → **Follow system**, then set the device/emulator system language to a matching tag (or closest) and relaunch.
3. Confirm **Speech language** (TTS) did **not** change when only App language changed.

Test on a debug or internal build. Prefer a physical device or emulator image that includes the target language pack.

### Flows to exercise

| ID | Flow | What to verify |
|----|------|----------------|
| F1 | Library | Nav label, empty state, add/import affordance, status chips |
| F2 | Import PDF | Importing state, success in library, failure message if forced |
| F3 | Playback | Play / pause / resume / stop / next / skip; segment labels; mini player |
| F4 | Settings — App language | Section title, hint, Follow system + all six options labeled |
| F5 | Settings — Speech / voice | Section titles distinct from App language; voice list usable |
| F6 | Settings — Ads & About | Ads/privacy copy, version, licenses screen, source link |
| F7 | Errors / empty / loading | Library load error, ebook missing, no extracted text, playback error |
| F8 | TalkBack (spot) | Critical controls announce localized `contentDescription`s |

### Matrix — explicit App language override

Mark each cell **P** (pass) / **F** (fail) / **N/A**.

| Flow | en-US | en-GB | es-ES | es-419 | pt-BR | pt-PT |
|------|-------|-------|-------|--------|-------|-------|
| F1 Library | | | | | | |
| F2 Import | | | | | | |
| F3 Playback | | | | | | |
| F4 App language | | | | | | |
| F5 Speech / voice | | | | | | |
| F6 Ads & About | | | | | | |
| F7 Errors / empty | | | | | | |
| F8 TalkBack spot | | | | | | |

### Matrix — Follow system

Cover at least one path per **language family** before wide release (full six if time allows).

| System language (approx.) | Expected effective UI | F1 | F2 | F3 | F4 | Notes |
|---------------------------|------------------------|----|----|----|----|-------|
| English (US) | en-US | | | | | |
| English (UK) | en-GB | | | | | |
| Spanish (Spain) | es-ES | | | | | |
| Spanish (e.g. Mexico) | es-419 | | | | | |
| Portuguese (Brazil) | pt-BR | | | | | |
| Portuguese (Portugal) | pt-PT | | | | | |
| Unsupported (e.g. de-DE) | en-US fallback | | | | | |

### Guardrail smoke (DoD)

Spot-check **crash-free import + short playback** in **≥ 2 non-English** locales:

| Locale | Import OK | Playback OK | Crash-free session | Tester | Date |
|--------|-----------|-------------|--------------------|--------|------|
| | ☐ | ☐ | ☐ | | |
| | ☐ | ☐ | ☐ | | |

### Go / no-go (QA)

| Result | Action |
|--------|--------|
| Any **F** on F1–F7 for a shipping locale | **Block** that locale or the release until fixed |
| Mixed-language screen (English island on non-EN UI) | **Fail** — treat as F |
| Crash / ANR during matrix | **Block** release |
| F8 TalkBack fail only | Prefer fix before wide release; document if deferred |
| All required cells **P** + guardrail smoke done | **Go** for Phase 1 UI locales |

---

## Release process link

Before widening distribution of a build that changed UI copy or locale wiring:

1. Run string parity + hardcoded UI unit tests (above).
2. Complete **Translation review checklist (US-12)** sign-off table.
3. Complete **QA matrix (US-13)** for override paths; sample follow-system paths.
4. Keep this file as the reusable template for future string additions.

Issues: [#40 US-12](https://github.com/alvloureiro/abra/issues/40), [#41 US-13](https://github.com/alvloureiro/abra/issues/41).
