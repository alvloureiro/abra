## Summary

<!-- What changed and why -->

> **Solo dev (default):** merge to `develop` and push — PRs are optional.

## Architecture gate

- [ ] `./gradlew architectureGate` passed locally
- [ ] On topic branch (`feature/...` or `hotfix/...`), not `main` / `develop`
- [ ] CI `ciGate` runs on develop push; NVD scan on release tags only

## Test plan

<!-- How you verified the change -->

## Pipeline artifacts (local only — not in git)

- BA: `docs/ba/<slug>-analysis.md`
- Backlog: `docs/roadmap/<slug>-backlog.md`
- Technical plan: `docs/roadmap/<slug>-technical-plan.md`
