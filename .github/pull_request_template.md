## Summary

<!-- What changed and why -->

> **Solo dev (default):** merge to `develop` and push — PRs are optional.

## Architecture gate

- [ ] `./gradlew architectureGate` passed locally
- [ ] On topic branch (`feature/...` or `hotfix/...`), not `main` / `develop`
- [ ] CI `ciGate` runs on develop push; NVD scan on release tags only

## Test plan

<!-- How you verified the change -->

## i18n (when UI copy or locales change)

- [ ] `StringResourceParityTest` / `HardcodedUiStringTest` still pass
- [ ] Follow [.github/contributing-i18n.md](contributing-i18n.md) translation review + QA matrix before wide release

## Pipeline artifacts (local only — not in git)

- BA: `docs/ba/<slug>-analysis.md`
- Backlog: `docs/roadmap/<slug>-backlog.md`
- Technical plan: `docs/roadmap/<slug>-technical-plan.md`
