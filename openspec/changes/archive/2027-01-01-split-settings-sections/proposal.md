# Proposal

## Why

Settings is currently a single flat form that mixes two unrelated preference domains (language and theme for the app interface, height and weight for measurement units) and offers no place for app information such as the version, developer, or source repository. As more settings are added, one long page becomes harder to scan. Splitting Settings into focused sections gives each group a clear entry point and makes room for an About page now.

## What Changes

- Replace the Settings body with a home list of three clickable surfaces, each with a leading icon, a semibold title, and a same-size subtitle listing its contents (no trailing chevron, no dynamic value summaries):
  - **User interface**: theme and language.
  - **Units**: height and weight.
  - **About**: version, developer, and GitHub link.
- Add dedicated child screens reached from Settings for User interface, Units, and About; back navigation returns to the Settings home.
- Keep existing preference controls and behavior unchanged: language (system/English/Spanish), theme (system/dark/light), height format, and weight format.
- Extract the preference controls so the onboarding preferences step keeps showing all four controls together on one screen.
- Add an About screen showing the app version (read from `BuildConfig.VERSION_NAME`), the developer name, and a link to the official GitHub repository that opens externally and reports a localized error without crashing when no app can handle it. No license row.
- Enable `BuildConfig` generation in `app/build.gradle.kts` and set the version to the pre-release line agreed for this stage: `versionName = "0.1.0-alpha01"` (and bump `versionCode` accordingly).
- Add localized copy for the new section and About labels in both English and Spanish strings.

## Capabilities

### New Capabilities

- `settings`: Section-based Settings navigation (home surfaces, User interface, Units, About), preserved preference and onboarding behavior, and About information including app version, developer, and external GitHub link.

### Modified Capabilities

<!-- No existing capability has its requirements changed. -->

## Impact

- `app/src/main/java/com/guimor/tennisumpire/feature/settings/` (home screen, new section roots/screens/components, shared preference controls)
- `app/src/main/java/com/guimor/tennisumpire/feature/onboarding/settings/` (uses the extracted preference controls without changing its single-page flow)
- `app/src/main/java/com/guimor/tennisumpire/navigation/NavRoutesRoot.kt` and `NavigationRoot.kt` (three new root routes and callbacks)
- `app/src/main/java/com/guimor/tennisumpire/ui/icons/code.kt` and `open_in_new.kt` (already added for the About screen)
- `app/src/main/res/values/strings.xml` and `app/src/main/res/values-es/strings.xml`
- `app/build.gradle.kts` (`buildFeatures.buildConfig = true`, version metadata)
- No changes to DataStore schema, repositories, ViewModel events/state, or existing unit tests. The committed `app/release/` artifacts are not regenerated.
