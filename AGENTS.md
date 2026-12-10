# AGENTS.md

Native Android app (Kotlin + Jetpack Compose) for umpiring tennis matches. One Gradle module:
`:app`, namespace/applicationId `com.guimor.tennisumpire`.

## Stack and toolchain

- Gradle 9.8.2 wrapper, AGP 9.5.3, Kotlin 2.5, Java 11 source/target, `minSdk 28`,
  `targetSdk 37`.
- `compileSdk` uses the AGP 9 DSL:
  `compileSdk { version = release(37) { minorApiLevel = 1 } }`. Keep that shape; plain
  `compileSdk = 37` is not equivalent.
- Every build prints an AGP warning that 37.1 is above the tested 37.0. It is expected; do not
  "fix" it by downgrading the SDK or adding `android.suppressUnsupportedCompileSdk`.
- Versions are deliberately bleeding-edge: Compose BOM `2026.12.00`, Material3 1.5.0,
  Navigation 3 `1.2.2`, Room 2.8.5 (KSP), Hilt 2.61, DataStore 1.3.0, Paging 3.5.3,
  Coil 3.6.3. Do not downgrade or "stabilize" dependencies unless asked.
- `local.properties` is untracked and must define `sdk.dir` pointing at an Android SDK.
- Gradle configuration cache is enabled (`org.gradle.configuration-cache=true`). Don't add
  build logic that breaks it.
- `README.md` still mentions SQLDelight; the local database is Room. Trust the code.
- `app/release/` contains a committed release APK plus baseline profiles. Don't regenerate or
  overwrite them unless the task asks for a release build.

## Commands

```bash
./gradlew :app:testDebugUnitTest     # the gate; run before every commit
./gradlew :app:testDebugUnitTest --tests "com.guimor.tennisumpire.feature.players.list.PlayersViewModelTest"
./gradlew :app:assembleDebug         # after changing production code
```

- There is no CI, formatter, or lint gate. `:app:testDebugUnitTest` is the only automated gate.
- Only the debug unit-test variant is supported. Unit tests (including Robolectric ones) run on
  the JVM.
- Debug builds are unoptimized and feel laggy. Don't diagnose performance from a debug build;
  compare against a release build.
- `buildTypes.release` uses the AGP 9.3+ `optimization { enable = true }` block, which turns on
  code shrinking, resource shrinking, and `proguard-android-optimize.txt` in one setting, with R8
  full mode by default. Keep rules live in `app/src/main/keepRules/` as `*.keep` files. Don't flip
  optimization or minification as a drive-by change. `settings.gradle.kts` pins
  `com.android.tools:r8:9.6.1`; leave the pin alone (the R8 bundled with AGP 9.2.1 could not parse
  Kotlin 2.5 metadata).

## No devices, ever

- **Never** test on a device or emulator: no `connectedAndroidTest`, no `adb`, no
  `installDebug`, no launching a build on a device or emulator, no manual UI checks, ever.
- Verify changes only with the JVM tests above. That is the whole loop; don't write new
  `androidTest` suites or run the existing ones.

## Golden rules

- Don't downgrade dependencies or "stabilize" versions unless explicitly asked.
- One DataStore only. Don't add a second preferences store or a parallel preferences flow.
- Canonical stored units are meters and kilograms. Convert at the form boundary.
- User-facing copy goes in `values/strings.xml` and `values-es/strings.xml`; never hardcode it.
  Validation and operation messages use `UiText(resourceId, args)`, never raw strings.
- `ui/icons/` is generated Compose vector code. Don't hand-edit it or test it.
- Screens follow `(uiState, onEvent)`. They never receive a ViewModel, collect a `StateFlow`, or
  mutate state directly; navigation lives in the Root.
- Tests: no MockK, no reflection, no `Thread.sleep`, no `@Config(sdk = ...)`.

## Detailed reference — load only what you need

- Before touching navigation, UI, or package structure → `docs/agents/architecture.md`
- Before touching Room, repositories, photos, or unit conversion → `docs/agents/data.md`
- Before writing or modifying tests → `docs/agents/testing.md`
- Before assuming something exists (Matches, Results) → `docs/agents/gotchas.md`

Read the matching file when the task enters that area; don't rely on memory of it.