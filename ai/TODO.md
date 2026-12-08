# Project status and TODO

## Observed as implemented or substantially present

- Compose-based projects, workspace, chat, settings, terminal, file editor, preview, and Android dashboard UI exist.
- Project creation, quick projects, ZIP import/extraction, public Git cloning, GitHub device login/repository browsing, project rename/delete, file operations, upload/export, attachments, drafts, multiple chats, and persisted open-file sessions are implemented in `MainViewModel`/UI.
- Claude Code, DeepSeek Harness, and Antigravity agent models/drivers/bridges are present, with provider selection, model discovery/validation, resumable conversation IDs, approvals, stop handling, and change review/checkpoints.
- Keystore-backed API-key storage, multiple provider keys, active-key selection, and secret cleanup exist.
- Ubuntu/PRoot runtime installation, optional Python/Android/C++/PHP stacks, runtime progress persistence, repair/migration helpers, and foreground notifications exist.
- Native process/JNI and PRoot build integration exists; submodules are checked out in the inspected working tree.
- Code-server management, loopback WebView preview, local provider format/routing gateways, and a per-project port allocator exist.
- Android project templates, on-device Gradle build support, APK metadata, package installation, launch, logcat/build diagnostics, and health checks exist.
- App update download/hash/signature/package/version verification and a local debug update-server workflow exist.
- Localization resources exist for English, Arabic, Spanish, Hindi, Russian, and Chinese; theme modes and code-server UI scale are persisted.
- Unit tests cover locale, model identity, local-network policy, model parsing/provider validation helpers, agent bridge parsing, routing, Android workflow helpers, runtime compatibility/repair, memory bounds, and diagnostics.
- No `TODO`, `FIXME`, `XXX`, or `HACK` markers were found in application source during inspection. Existing TODO material is in the legacy `ai/To-do.md` and user-facing project notes.

## Known inconsistencies or likely broken/needs verification

- The checked-out repository is `pocket-ide`, but README/build/release strings still reference `Mobile-Harness`, `MobileHarness`, `techjarves/Mobile-Harness`, and old package/release URLs. Decide the canonical branding/repository/package/update-feed identity before release (some intended values are unsure).
- `app/build.gradle.kts` sets namespace `com.jarves.mh` but application ID `IDE.POCKET`, while several scripts/manifest-related commands refer to `com.jarves.mh`; verify install/update behavior for every flavor.
- The Gradle wrapper file is not executable in this checkout/sandbox (`Permission denied` when invoking `./gradlew`); `bash ./gradlew ...` works around this locally, but executable mode should be checked for normal developer use.
- `RuntimeBridge.kt` has `startSession(...)` and `respondToApproval(...)` appearing adjacent on one physical line in the inspected source. It may still compile, but formatting/readability should be verified.
- `bash ./gradlew testOnlineDebugUnitTest --no-daemon` reaches Gradle configuration but fails before tests because no Android SDK is configured (`ANDROID_HOME` is unset and `/tmp/pocket-ide/local.properties` has no `sdk.dir`). Gradle also reports a non-blocking Kotlin `jvmTarget` deprecation warning.
- README build commands use generic `assembleDebug`/`testDebugUnitTest`, while current configuration has online/offline product flavors. Confirm which commands are intended for contributors.
- Release helper scripts contain macOS-specific `security` and `stat -f` usage; verify portability if Linux/Android development environments are supported.
- Runtime bundle archives are ignored and may not be present in a fresh clone; verify online/offline build prerequisites and distribution workflow.
- There is no obvious instrumented/UI test suite in the tracked inventory; device behavior such as WebView fullscreen/navigation, foreground-service restrictions, package installation, and Android build execution needs real-device testing.

## User-requested backlog from existing project notes

- Fix code-server/multi-project shared-codebase loading; support multiple code-server sessions and background persistence.
- Improve code-server fullscreen mode, exit/navigation controls, notification controls, drawer behavior during work/builds, terminal limitations, terminal fullscreen, and extra-key layout.
- Improve overall UI/UX, theme/curve combinations, major visual redesign, landscape layout, logo, and README.
- Add chat auto-drafts (partially present: chat drafts are already implemented), continue-without-AI behavior, split two-file view, slash-command/plugin choices, project search, and possible child-agent support.
- Increase local upload size beyond the reported 100 MB limit; verify whether a hard limit still exists.
- Add complete project backup/restore including chats, source, installed toolchain metadata, missing-tool installation, and ZIP extraction (ZIP import/extraction is already present; full backup/restore is not confirmed).
- Add richer Git client functionality, Android development environment/toolchain support (substantial support already exists), native runtime installation guidance, speech input, build version/history management, and optional external storage control.
- Evaluate safe ADB/automation support for Android development agents; this is high-risk and requires an explicit security design.

## Suggested next checks before coding features

1. Resolve and document canonical identity: repository URL, app label, application ID, package commands, release/update URLs, and README branding.
2. Complete/verify the pending Gradle unit-test run and record the result.
3. Build online and offline debug variants in a properly configured Android SDK/NDK environment.
4. Reproduce the code-server multi-workspace issue on a device and inspect `CodeServerManager` plus workspace-root configuration before redesigning it.
5. Convert the backlog into small issue-sized tasks, starting with a reproducible bug and an acceptance test.
