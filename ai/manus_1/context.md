# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace combining Jetpack Compose UI, project/file/chat workflows, AI coding agents, terminal, local previews, and Android build/install support.

## Implemented features

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies in app-private per-project history, preserve logs, support build-again, and delete retained internal copies.

The modern file tree tracks folders whose contents were actually requested. A cached asynchronous `childCount` is not treated as proof that child rows are loaded. The first tap requests a folder and keeps it open; later taps collapse it. Refresh clears stale state. Connected guide lines remain intact.

## Latest build-failure action

The first folder regression correction failed Kotlin compilation because `filter { ... }` returned a `List<String>` while `loadedDirectories` is a `Set<String>`. The cleanup now calls `.toSet()`. No folder behavior was removed.

## Validation and Git state

The sandbox has no Android SDK, so local Gradle compilation remains unavailable. GitHub Actions is authoritative. Previous fixes were pushed to `origin/main`; the Set/List correction is pending commit and push.
