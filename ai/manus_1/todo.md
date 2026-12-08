# Manus 1 TODO and status

## Completed

The modern file drawer now opens an unloaded folder on its first tap, collapses a loaded folder on the next tap, and displays structural guide lines. The Android dashboard now presents History, Build, and Health in that order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies internally, preserve logs and metadata in history, support build-again, and allow deletion of retained internal copies. The feature and duplicate-resource fix were pushed to `origin/main`.

## Latest build-failure action

GitHub Actions reported a Kotlin compiler error because `MaterialTheme.colorScheme.outlineVariant` was called inside the `Canvas` drawing callback used for tree guides. The color lookup has been moved into the surrounding composable scope without removing the guide-line behavior. This fix is pending commit/push and should trigger the next APK action.

## Validation

The sandbox still has no Android SDK, so local Gradle compilation cannot run. GitHub Actions remains the authoritative APK build environment.

## Remaining follow-up

Inspect the next GitHub Actions run. Then review on-device guide-line appearance, empty-folder taps, dialog keyboard/insets behavior, history export/delete behavior, and whether optional version metadata should also modify compiled Gradle manifest versions for arbitrary imported projects.
