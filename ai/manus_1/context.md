# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace combining Jetpack Compose UI, project/file/chat workflows, AI coding agents, terminal, local previews, and Android build/install support.

## Implemented features

The modern file tree opens unloaded folders on the first tap, collapses loaded folders on the next tap, and renders connected depth guide lines. The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata, auto-number omitted versions, retain successful APK copies in app-private per-project history, preserve logs, support build-again, and delete retained internal copies.

## Latest build-failure action

The first corrective build exposed a Kotlin compiler error at `PocketDevApp.kt:6671`: `MaterialTheme.colorScheme` was called inside a `Canvas` drawing lambda. The guide color is now resolved in the surrounding `Row` composable and passed into `Canvas`; the tree-guide feature remains intact.

The earlier duplicate-resource failure was fixed by removing duplicate `android_build_again` and `android_delete_build` declarations. The next corrective commit is authorized for push and should start a fresh GitHub Actions APK build.

## Validation and Git state

The sandbox has no Android SDK, so local Gradle compilation remains unavailable. GitHub Actions is the authoritative APK build environment. Previous feature/fix commits were pushed to `origin/main`; this Compose compiler fix is pending commit and push.
