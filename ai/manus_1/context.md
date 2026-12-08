# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace. It combines Jetpack Compose UI, project/file/chat workflows, AI coding agents, a terminal, local web/code-server previews, and on-device Android build/install support.

## Implemented in this session

- Modern file-tree folder taps now distinguish an unloaded directory from an already-loaded open directory. The first tap loads children and leaves the folder open; a later tap collapses it.
- Modern file-tree rows now render connected vertical/horizontal guide segments based on depth.
- Android dashboard tabs now use the requested order: History, Build, Health. Existing overview/logcat branches remain for compatibility with the current dashboard implementation.
- Build/force-build/build-and-run actions can open a Compose dialog for optional numeric version code and optional build name. Blank version codes use the next history version automatically.
- Successful APK builds are copied into app-private `filesDir/android-builds/<projectId>/history/` and persisted in a JSON history file, retaining up to 30 entries with metadata and logs.
- History UI shows build name, version, APK filename/size, build-again, and delete-internal-copy actions. The existing current-APK SAF export remains available from the build menu.

## Architecture

`MainActivity` creates `MainViewModel` and composes `PocketDevApp`. Compose screens render onboarding, projects, settings, terminal, workspace/chat, file editing, previews, Android builds, and diagnostics. `MainViewModel` owns the primary state flow and coordinates durable operations.

Android history is intentionally implemented with the existing app-private JSON persistence pattern rather than adding a database. `AndroidBuildMetadata` and `AndroidBuildHistoryEntry` live in `runtime/AndroidBuildSupport.kt`; `AppUiState.androidBuildHistory` is populated when a project opens and updated after successful retention/deletion.

## Verified environment limitation

`bash ./gradlew testOnlineDebugUnitTest --no-daemon` still cannot configure the project because the sandbox has no Android SDK (`ANDROID_HOME` unset and no valid `local.properties` sdk.dir). `git diff --check` passes. Full Kotlin compilation remains unverified in this environment.

The repository is on `main`. The user explicitly authorized committing and pushing this feature after requesting that Manus 1 keep updating its memory files. Feature commit `1127729` was pushed to `origin/main`. The source changes remain subject to the Android SDK validation limitation.
