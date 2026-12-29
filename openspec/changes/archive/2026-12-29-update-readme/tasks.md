# Tasks

## 1. Rewrite README

- [x] 1.1 Rewrite `README.md` in English with the agreed concise sections (status, screenshots, features, roadmap, tech stack, development, contributing, license) and verify it stays around 50-60 lines without stale SQLDelight references (`grep -i sqldelight README.md` returns nothing)
- [x] 1.2 Add the screenshots grid referencing the six existing files in `docs/screenshots/` and verify every referenced path exists on disk
- [x] 1.3 Verify the status, features, and roadmap accurately match the project (players, rules, onboarding, and settings implemented; matches/results data layer only) and that links to `AGENTS.md`, `docs/agents/`, `LICENSE`, and the author profile are valid
- [x] 1.4 Verify the development section documents the build/test commands that actually exist (`./gradlew :app:assembleDebug`, `./gradlew :app:testDebugUnitTest`) and the required SDK/JDK
