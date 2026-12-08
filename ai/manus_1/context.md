# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace combining Jetpack Compose UI, project/file/chat workflows, AI coding agents, terminal, local previews, and Android build/install support.

## Implemented features

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata plus optional description and APK filename. Successful APKs are retained in app-private per-project history using a sanitized requested filename, with backward-compatible JSON persistence, logs, and description visible in history. Existing build-again and delete-retained-copy behavior remains.

The modern file drawer now has a Backup project control beside upload. Backup mode reuses `ExportSelection`, renders larger 16dp/2dp tree guide segments and larger checkboxes, supports recursive folder/file selection, keeps folder-name taps available for expansion/collapse, and provides select-all/cancel/download actions. Existing safe ZIP traversal remains the export authority.

Modern folder navigation is not gated by AI/build mutation guards. `loadProjectDirectory` now merges against the latest workspace state after asynchronous reads so concurrent folder loads do not overwrite one another. Destructive file mutations remain guarded while work is active.

## Validation and Git state

`git diff --check`, XML parsing, duplicate-resource checks, and required-resource checks pass. Local Gradle compilation was attempted with `bash ./gradlew :app:compileOnlineDebugKotlin --no-daemon` but cannot configure because the sandbox has no Android SDK or `ANDROID_HOME`; GitHub Actions is authoritative. The previous run `48047381070` for commit `72eb2f1` completed successfully. Current feature changes are pending commit/push and a new workflow run.
