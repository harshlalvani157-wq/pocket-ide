# Manus 1 TODO and status

## Completed

The modern file drawer now opens an unloaded folder on its first tap, collapses a loaded folder on the next tap, and displays structural guide lines. The Android dashboard now presents History, Build, and Health in that order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies internally, preserve logs and metadata in history, support build-again, and allow deletion of retained internal copies. The feature was committed as `1127729` and pushed to `origin/main`; the memory update was pushed as `abf74a2`.

## Build failure action

The GitHub Actions APK build failed during Android resource merging because `android_build_again` and `android_delete_build` were each declared twice in `app/src/main/res/values/strings.xml`. The duplicate declarations have been removed. The latest resource check reports no duplicate string names, and `git diff --check` passes. The corrective commit is ready to push and should start a new GitHub Actions build automatically.

## Validation

The sandbox still has no Android SDK, so local Gradle compilation cannot run. GitHub Actions is the authoritative APK build environment for this action.

## Remaining follow-up

After the corrective GitHub Actions run completes, inspect its result. On-device review should confirm guide-line appearance, empty-folder taps, dialog keyboard/insets behavior, history export/delete behavior, and whether optional version metadata should also modify compiled Gradle manifest versions for arbitrary imported projects.
