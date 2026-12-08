# Manus 1 TODO and status

## Completed

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies internally, preserve logs and metadata in history, support build-again, and allow deleting retained internal copies. Folder opening now distinguishes actual loaded directories from asynchronous metadata and refreshes correctly.

## Latest build-failure action

GitHub Actions reported a Kotlin type mismatch at `PocketDevApp.kt:6432`: filtering a set produced a list assigned to `loadedDirectories`. The fix adds `.toSet()` and preserves the folder-loading behavior. This correction is pending commit/push and should trigger a fresh APK action.

## Validation

The sandbox still has no Android SDK, so local Gradle compilation cannot run. GitHub Actions remains authoritative.

## Remaining follow-up

Inspect the next GitHub Actions run and then verify folder opening and creating files inside folders on-device.
