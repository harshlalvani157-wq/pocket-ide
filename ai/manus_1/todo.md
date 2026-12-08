# Manus 1 TODO and status

## Completed

The modern file drawer now opens an unloaded folder on its first tap, collapses a loaded folder on the next tap, and displays structural guide lines. The Android dashboard now presents History, Build, and Health in that order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies internally, preserve logs and metadata in history, support build-again, and allow deletion of retained internal copies. The nested memory files have been kept current.

## Validation

`git diff --check` passes and the strings XML parses successfully. The Gradle unit-test command was attempted with `bash ./gradlew testOnlineDebugUnitTest --no-daemon`, but configuration stops before compilation because the sandbox has no Android SDK. The feature was committed as `1127729` and pushed to `origin/main` after explicit user authorization. The Manus 1 memory update recording that push is included in the follow-up commit.

## Remaining follow-up

The feature still needs an Android-SDK-backed compile/test pass. On-device review should confirm the guide-line appearance, empty-folder tap behavior, dialog keyboard/insets behavior, and whether users expect the optional version code to modify the compiled Gradle manifest version for arbitrary imported projects. A per-history-entry SAF export picker can be added if exporting only the current APK from the build menu is not sufficient. Localized translations for the new base-resource strings should also be added if the existing localization policy requires translated coverage.
