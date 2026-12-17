# Verification

Device: Android 17 (SDK 37), 1080×2340, debug build.

## Startup gate (tasks 3.2, 3.3)

- Onboarding pending, cold start: first screen is Onboarding, no white background and no
  intermediate screen.
- Onboarding completed (seeded `is_onboarding_finished = true`, theme `LIGHT`), cold start: first
  content frame is light and the first screen is Main.
- `adb shell grep` over `app/src/main/java` finds no `runBlocking`.

## First Settings open (task 4.1)

Measured with `dumpsys gfxinfo com.guimor.tennisumpire` after `reset`, tapping the Settings icon
once, first open in a cold process after the launch settled:

| Metric | Value |
| --- | --- |
| Frames rendered | 50 |
| Janky frames | 2 (4.00 %) |
| p50 | 9 ms |
| p90 | 17 ms |
| p99 | 53 ms |
| Worst frame | 53 ms |

Histogram (non-zero buckets): 8 ms=8, 9 ms=33, 10 ms=2, 11 ms=2, 17 ms=1, 20 ms=3, 53 ms=1.

The Settings form starts from the already-loaded app-scoped value, so there is no
`Loading` → `Loaded` second composition pass. The stored selection is visible in the first
composed frame (verified by screenshot: theme, height and weight selections already checked).

For reference, the very first Settings open right after install, with class loading and JIT still
cold, showed p90 10 ms, p99 850 ms, worst 850 ms; the second open in the same process showed
p90 11 ms, p99 48 ms, worst 48 ms.

## Functional regression (task 4.2)

- Theme change: selecting Dark re-renders the whole app immediately; the activity is not
  recreated.
- Language change: switching to English re-renders the app in English and keeps the Settings
  screen; no crash.
- Height and weight formats: `EditOrNewPlayerViewModelTest` asserts the form reads the stored
  formats (`FEET`, `POUNDS`); the device check opened the new-player form successfully.
- Onboarding completion: tapping "Estoy listo" navigates automatically to Main and persists
  `is_onboarding_finished = true`.
- Process death: with the onboarding completed and Settings open, `am kill` + relaunch restores
  Settings. With onboarding pending on page 2, `am kill` + relaunch restores the Onboarding flow.
