# Tasks

## 1. Timing label copy

- [x] 1.1 Update the English timing label strings in `app/src/main/res/values/strings.xml`:
  `Between points` → `Time between points`, `Changeover break` → `Break at change of ends`,
  `Set break` → `Break between sets` (keep `Change of ends` unchanged). Verify with
  `grep` that the four timing labels read as intended in the file.
- [x] 1.2 Update the Spanish timing label strings in `app/src/main/res/values-es/strings.xml`:
  `Entre puntos` → `Tiempo entre puntos` and `Descanso de cambio de lado` →
  `Descanso por cambio de lado` (keep `Cambios de lado` and `Descanso entre sets`
  unchanged). Verify with `grep` that both files share the same string keys with translated
  values.

## 2. Verification

- [x] 2.1 Confirm `TimingSection.kt` and `RuleDetailsCard.kt` reference the updated keys
  without hardcoded labels (no literal timing copy in production Kotlin) and that no
  behavior or technical identifiers (`CHANGEOVER`, `changeoverEnabled`, etc.) changed.
- [x] 2.2 Run `./gradlew :app:testDebugUnitTest` and verify the full unit-test suite passes.
