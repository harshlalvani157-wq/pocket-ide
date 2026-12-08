# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace combining Jetpack Compose UI, project/file/chat workflows, AI coding agents, terminal, local previews, and Android build/install support.

## Implemented features

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies in app-private per-project history, preserve logs, support build-again, and delete retained internal copies.

The modern file tree now tracks folders whose contents were actually requested. A cached asynchronous `childCount` is not treated as proof that child rows are loaded. The first tap on a folder requests its directory and keeps it open; a later tap collapses it. Manual refresh clears stale loaded/collapsed markers. Connected depth guide lines remain rendered with theme color resolved outside the Canvas drawing callback.

## Latest folder-failure action

The previous folder implementation incorrectly treated `WorkspaceEntry.childCount` metadata as loaded content. This caused folders with cached counts to collapse without loading children and made creating/seeing files inside them appear broken. The fix uses an explicit `loadedDirectories` UI set plus actual descendant rows, and always reloads when reopening a collapsed directory.

## Validation and Git state

The sandbox has no Android SDK, so local Gradle compilation remains unavailable. GitHub Actions is the authoritative APK build environment. Previous feature/build-fix commits were pushed to `origin/main`; this folder regression fix is pending commit and push.
