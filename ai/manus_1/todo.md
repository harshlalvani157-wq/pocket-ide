# Manus 1 TODO and status

## Completed

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies internally, preserve logs and metadata in history, support build-again, and allow deleting retained internal copies. The feature and prior APK build fixes were pushed to `origin/main`.

The folder regression was diagnosed and fixed: asynchronous child-count metadata is no longer treated as loaded directory content. The modern tree now tracks actual load requests, reloads collapsed folders, and clears stale markers on refresh. This preserves folder creation and visibility behavior.

## Validation and next action

The sandbox still has no Android SDK, so local Gradle compilation cannot run. The correction is pending commit/push and should trigger a new GitHub Actions APK action. After that run, inspect the result and verify folder creation/opening on-device.
