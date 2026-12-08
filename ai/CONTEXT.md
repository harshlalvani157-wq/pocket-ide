# Pocket IDE project context

## What this project is

Pocket IDE is an Android application intended to provide a mobile software-development workspace. It combines a Jetpack Compose UI, project/file/chat workflows, AI coding agents, an in-app terminal, local web/code-server previews, and on-device Android build/install support. The README describes a private ARM64 Ubuntu 20.04 userspace running under PRoot; the exact runtime bundle contents are represented by generated/downloaded assets and installer logic.

The repository is named `pocket-ide`, but several repository strings still say `Mobile-Harness`, `MobileHarness`, or point at `techjarves/Mobile-Harness` (observed inconsistency; the intended canonical project identity is unsure).

## Stack and platform

- Android app module, namespace `com.jarves.mh`; application ID is `IDE.POCKET` in `app/build.gradle.kts`.
- Kotlin 2.2.21, Java/Kotlin JVM target 17, Android Gradle Plugin 8.13.2, Gradle wrapper 8.14, compile SDK 36, minimum SDK 28.
- Jetpack Compose with Material 3, AndroidX lifecycle/view-model/coroutines, Commons Compress, and zstd-jni.
- Native C/C++/ASM layer built with CMake 3.22.1 and NDK `28.2.13676358` by default. Native output is ARM64-only (`arm64-v8a`).
- Bundled native dependencies/submodules include PRoot, libandroid-shmem, and talloc.
- Unit tests use JUnit 4 and `app/src/test`.

## Main flow and how parts connect

1. `MainActivity` creates the activity-scoped `MainViewModel`, applies the selected language and theme, and composes `PocketDevApp`.
2. `PocketDevApp.kt`, `SettingsScreenModern.kt`, and `TerminalScreen.kt` render onboarding, projects, workspace/chat, file/editor, preview, settings, terminal, Android build, and diagnostics screens.
3. `MainViewModel` owns the main `StateFlow<AppUiState>` and coordinates projects, chats, files, uploads/exports, provider setup, GitHub operations, runtime setup, code-server, Android builds, updates, and agent sessions.
4. `Models.kt` contains provider/agent/project/chat/file/change/runtime event models. `RuntimeEvent` is the event contract used by agent bridges and the UI.
5. `AppPreferences` stores settings, project indexes, chat indexes/messages, open-file sessions, drafts, and agent/provider metadata. Chat files live under app-private `files/chats`; project workspaces/checkpoints are app-private.
6. `ApiKeyVault` stores provider secrets encrypted with Android Keystore AES-GCM. The UI only handles entered credentials and delegates storage to the vault.
7. `AgentRegistry` selects one of the built-in Claude Code, DeepSeek Harness, or Antigravity drivers. Each driver exposes a `RuntimeBridge` implementation while shared UI code uses the common event interface.
8. Runtime bridges launch CLI processes through `RuntimeInstaller` and `NativeSpawnProcess`. The native `pocketspawn` JNI library starts and controls processes; PRoot and its loader execute the Linux userspace.
9. `RuntimeSetupService` performs long-running runtime/toolchain installation in a foreground service with persisted progress/log snapshots and a wake lock. `RuntimeExecutionService` reports active agent/build work with notifications and a wake lock.
10. `CodeServerManager` starts per-project code-server processes on loopback ports. `LocalFormatGateway` and `OpenRouterRoutingGateway` provide local translation/routing endpoints for compatible providers. WebView preview code restricts preview navigation to loopback/local URLs.
11. Android project support is implemented by `AndroidProjectTemplateGenerator`, `AndroidBuildSupport`, `AndroidAppInstaller`, and related ViewModel/UI code. APK installation is handed to Android's package installer after checks.
12. `AppUpdater` checks a JSON manifest, verifies download size/hash/package/version/signature, and hands the APK to the system installer.

## Important folders

- `app/src/main/java/com/jarves/mh/data`: preferences and encrypted API-key storage.
- `app/src/main/java/com/jarves/mh/model`: domain/data models and provider/agent definitions.
- `app/src/main/java/com/jarves/mh/network`: GitHub API, provider API/model discovery, and local-network URL policy.
- `app/src/main/java/com/jarves/mh/runtime`: installer, PRoot/native process integration, agent bridges, services, code-server, Android build/install, checkpoints, and gateways.
- `app/src/main/java/com/jarves/mh/ui`: Compose screens, ViewModel, formatting/markdown/syntax helpers, theme, and localization.
- `app/src/main/cpp`: JNI/native process launcher and PRoot build integration.
- `app/src/main/res`: Android resources and localized strings for English, Arabic, Spanish, Hindi, Russian, and Chinese.
- `app/src/test`: unit tests for locale, models, network parsing/policy, runtime bridges, Android workflow, memory bounds, diagnostics, and routing.
- `dist/runtime-bundles`: runtime bundle manifest and local bundle inputs; large `.tar.zst` files are ignored.
- `third_party`: PRoot/libandroid-shmem submodules and vendored talloc sources.
- `scripts`: Play release, phone install, local updater test server, and runtime-bundle helper scripts.
- `docs`, `fastlane`, `fdroid`: release, store, testing, and distribution metadata.
- `ai`: project-memory documents. Existing lowercase files are legacy/placeholder notes; these uppercase files are the canonical requested memory set.

## Build, test, and run

From the repository root:

```bash
# The checked-out wrapper is not executable in this sandbox; use ./gradlew when executable,
# or bash ./gradlew as needed.
bash ./gradlew testOnlineDebugUnitTest
bash ./gradlew assembleOnlineDebug
bash ./gradlew assembleOfflineDebug
bash ./gradlew lintOnlineDebug
```

The README also documents `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, and `./gradlew lintDebug`, but the configured product flavors are `online` and `offline`, so flavor-specific tasks are the safer current commands. `scripts/install-phone.sh` builds/installs the online debug variant with ADB. `scripts/build-play-release.sh` is a macOS-oriented signed Play build helper and expects external signing secrets. The exact required local Android SDK/NDK installation is environment-dependent (unsure).

Runtime setup is normally initiated from the app onboarding/settings UI. Online builds download runtime assets; offline builds package generated runtime assets when the expected bundles exist. The app is designed for ARM64 Android devices; native builds on non-ARM64 targets are intentionally rejected.
