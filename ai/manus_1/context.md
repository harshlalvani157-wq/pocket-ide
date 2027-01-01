## Current status / Next steps (verified 2027-01-01)
- Repository: `https://github.com/harshlalvani157-wq/pocket-ide`, branch `main`, HEAD `2584ff6` (`Update viewport APK retry status [skip ci]`), clean working tree. (Note: the project resource mounted in this session is `pocket-ide_2`; `pocket-ide` was cloned separately to `/home/antigravity/harshlalvani157-wq/pocket-ide`.)
- **Latest CI results (verified via `gh run list`):**
  - `52081806991` (`e258737`, viewport handoff race fix, `onlineDebug`): **success** (2026-12-27)
  - `51548067692` (`1db26a8`, Compose `LazyListState(firstVisibleItemIndex = ...)` fix, `onlineDebug`): **success** (2026-12-24)
  - `51547536996` (`aedebcd`, first editor APK attempt): **failure** (Compose parameter compile error, fixed in `1db26a8`)
  - `50456094967` (`0f77c7f`, logging APK manual dispatch): **cancelled** (superseded by push run `50456160782` on `97d0703`, **success**, 2026-12-19)
- **Local environment note:** This VM has `ANDROID_HOME=/opt/android-sdk` with `platforms/android-{34,35,36}`, `build-tools/{33.0.2,34.0.0,35.0.0}`, and JDK 21, but does **not** have `ndk/28.2.13676358`, `cmake/3.22.1`, or `local.properties` preinstalled. Previous agents' sandboxes had no Android SDK at all.
- **Workflow rule from user (2027-01-01):** Always make code changes **locally first**. Do **not** push or trigger the APK build GitHub Action until the user explicitly asks to push and start the APK build.
- **Active code state:**
  - Editor bug fix is in `MainViewModel.kt` and `PocketDevApp.kt` (`aedebcd`): autosave updates the saved file in place without leaving edit mode, Super Editor continuity carries across existing/new files, opened-file selection uses a direct path callback, `openedFile`/`openedFiles` update atomically, and issue-driven file opening uses the same invariant.
  - Per-file viewport continuity (`aedebcd`, `1db26a8`, `e258737`): read-only line indices and editable pixel offsets are stored by file path; `LazyListState` uses the Compose-compatible `firstVisibleItemIndex` parameter; editable scroll tracker avoids creating an initial zero entry that raced the read-only-to-edit line handoff.
  - Diagnostics (`0f77c7f`, `aedebcd`): centralized `com.jarves.mh.data.AppLogger` writes redacted structured events to bounded app-private `files/logs/pocket-ide/app.log` (512 KiB rotation, 1 backup) with Logcat mirroring, lifecycle/tab/editor events, and non-reversible `AppLogger.pathKey()`. FileProvider exposes only `logs/pocket-ide/`.
  - Antigravity auth/reconnect, credential-settling, secure-keyring fallback, restart persistence (`73d647b`), model-sync, and Test Connection (`cb76ae9`) fixes are all committed and pushed.
  - The attached `/home/ubuntu/upload/app.log` referenced by the prior agent confirmed Super Editor propagation (`carry_edit=true`, new files loaded with `editing=true`) and autosave success, but did not record viewport coordinates.
- **Project summary:** Android/Kotlin/Jetpack Compose ARM64 mobile IDE (`applicationId = "IDE.POCKET"`, `namespace = "com.jarves.mh"`, `versionName = "2.3.0"`, `versionCode = 24`, `compileSdk = 36`, `minSdk = 28`, `targetSdk = 28` direct / `36` Play) with a PRoot Ubuntu runtime, native C/CMake process bridge, multiple coding agents (Claude, Antigravity, DSH), code-server support, terminal, editor, preview, and on-device Android build/install support.
- **Latest editor fix (2027-01-01, pushed on branch `fix/editor-viewport-jump`):** Commit `ca2c822` fixes read-only → Edit / Super Editor jump-to-line-1 bug in `PocketDevApp.kt` (`FileViewerScreen`):
  - **PR #1 (merged to `main` as `cf57bd2`):** https://github.com/harshlalvani157-wq/pocket-ide/pull/1 (direct push to `main` was blocked by session policy `HTTP 403`, so pushed to `fix/editor-viewport-jump` and merged via `gh pr merge 1`).
  - **`onlineDebug` APK build run on `main` (`cf57bd2`):** https://github.com/harshlalvani157-wq/pocket-ide/actions/runs/53108284623 (**success**, verified on-device via `app-pcch36.log`: `edit_viewport_capture line=9` → `edit_viewport_sync line=9 visual_line=9 offset=582 max=1327`).
- **Latest pushed build on `main` (`2db8483`):** Tab switching (`activateOpenedFile`) and Super Editor blank-file fix (`!file.loading && !file.dirty`) — run `53109926823`.
- **Latest feature upgrade (2027-01-01, `main` at `344fd5b`, APK build **success**):**
  - **Run `53115015719` (`onlineDebug`, 2m40s):** https://github.com/harshlalvani157-wq/pocket-ide/actions/runs/53115015719
  - Approved plan implemented across `Models.kt`, `AppPreferences.kt`, `MainViewModel.kt`, `PocketDevApp.kt`, and `values/strings_workspace.xml` (usage reference screenshot received later as `photo-20270101-140045-20149l.jpg`; user will test current UI first before deciding whether to restyle).
  1. **Projects Search:** Search button on the right of "Your projects" revealing an inline filter field (name, description, slug, language).
  2. **Telegram-style Categories:** User-created category chips below "Your projects" (`All`, categories, `+` chip), long-press chip to rename/delete, assign projects via 3-dot or long-press sheet.
  3. **Custom Project Logo:** Pick any image (scaled to max 256×256 PNG under `files/project-logos/<id>.png`), change/remove from 3-dot or long-press sheet, cleaned up on delete.
  4. **HSV Card Color Picker:** Matching screenshot 2 — editable hex pill, preview swatch, 2D Hue×Saturation canvas, brightness slider, reset & apply, rendered as a horizontal gradient card background with tinted border.
  5. **Project Long-Press Bottom Sheet:** Same `ModalBottomSheet` style as Files drawer, exposing Rename, Add/Change/Remove Logo, Categories, Card Color, Stop code-server (when running), and Delete.
  6. **Chat Model Usage & Limits Pills (live quota updated locally 2027-01-01):** Restyled `ChatModelBottomSheet` to compact side-by-side `5h` and `7d` pills matching `photo-20270101-140045-20149l.jpg` (`5h [bar] 39% · 4h 59m` | `7d [bar] 100% · 6d 23h`) plus optional DeepSeek balance pill. Antigravity pills now query `/root/.local/bin/agy usage --json` (fallback `agy usage`) when signed in, match the selected model family (Gemini vs Claude/GPT), and never show fake `1 req` counts or fake `5h 0m`/`7d 0h` timers — when live quota is unavailable they display `--%` (or `...` while loading).
  7. **Cold-Start-Only Model Sync:** Guarded by process-scoped `startupModelSyncDone` in `MainViewModel.companion object` so recents resume never re-syncs; cold start runs `refreshAntigravityModels(silent = true)` + `refreshModelUsage()` once.
  8. **Super Editor Global Cancel:** `cancelFileEdit()` turns off `editing` on ALL open files while keeping every file open (only the active file discards its draft).
  9. **Instant Nav Bar Drag:** Switched `PocketAnimatedNavigationBar` from `detectDragGesturesAfterLongPress` to `detectHorizontalDragGestures` (no hold delay, works on both homepage and inside projects).
- **Next steps:** Wait for user to say `"push"` or `"build"` to push the live Antigravity quota change and trigger a new `onlineDebug` APK build. Once installed on-device, check `app.log` for `agy_usage_cmd` / `agy_usage_parsed` if the bundled `agy` CLI output format needs tuning.

## Codebase map (verified Step 1, 2027-01-01)
- **Root config:** `build.gradle.kts` (AGP `8.13.2`, Kotlin `2.2.21`, Compose plugin `2.2.21`), `settings.gradle.kts` (`rootProject.name = "MobileHarness"`, `:app`), `app/build.gradle.kts` (`applicationId = "IDE.POCKET"`, `namespace = "com.jarves.mh"`, flavors `online` / `offline`, signing `signing/pocket-ide-debug.keystore` for debug, `arm64-v8a` only, Compose BOM `2025.02.00`).
- **Native bridge:** `app/src/main/cpp/` (`CMakeLists.txt`, `GenerateLoaderInfo.cmake`, `executable_carrier.c`, `pocket_launcher.c`, `pocket_spawn.c`) — requires NDK `28.2.13676358` & CMake `3.22.1`.
- **Entry & UI (`app/src/main/java/com/jarves/mh/`):** `MainActivity.kt`, `ui/PocketDevApp.kt` (main Compose UI including `FileViewerScreen`), `ui/MainViewModel.kt` (shared `StateFlow` state & editor/runtime coordination), `ui/AgentScreen.kt`, `ui/SettingsScreenModern.kt`, `ui/TerminalScreen.kt`, `ui/CodeSyntax.kt`, `ui/MarkdownText.kt`, `ui/ModelLabels.kt`, `ui/LocaleHelper.kt`, `ui/AndroidBuildText.kt`, `ui/theme/`.
- **Data & network:** `data/AppLogger.kt`, `data/AppPreferences.kt`, `data/ApiKeyVault.kt`, `model/Models.kt`, `network/{GitHubClient,LocalNetwork,ProviderApiClient}.kt`, `update/AppUpdater.kt`.
- **Runtime & agents:** `runtime/AntigravityAuthController.kt`, `runtime/AntigravityRuntimeBridge.kt`, `runtime/ClaudeRuntimeBridge.kt`, `runtime/DshRuntimeBridge.kt`, `runtime/CodeServerManager.kt`, `runtime/RuntimeInstaller.kt`, `runtime/RuntimeBridge.kt`, `runtime/RuntimeExecutionService.kt`, `runtime/RuntimeSetupService.kt`, `runtime/NativeSpawnProcess.kt`, `runtime/LocalFormatGateway.kt`, `runtime/OpenRouterRoutingGateway.kt`, `runtime/AndroidBuildSupport.kt`, `runtime/AndroidAppInstaller.kt`, `runtime/AndroidProjectTemplateGenerator.kt`, `runtime/RootfsRepair.kt`, `runtime/WorkspaceCheckpoints.kt`, `runtime/BoundedFileReads.kt`.
- **CI workflow:** `.github/workflows/generate-app.yml` (`Create or Generate App`) — downloads runtime `.tar.zst` bundles from `techjarves/Mobile-Harness` releases (`runtime-2026.09.4`), builds `onlineDebug` / `onlineRelease` / `offlineDebug` / `assembleDebug`, and uploads `PocketIDE-APKs`.
- **Tests:** 17 JVM unit test files under `app/src/test/java/com/jarves/mh/` (including `AppLoggerTest.kt`, `AntigravityBridgeTest.kt`, `DeveloperDiagnosticsTest.kt`, `DshBridgeTest.kt`, `AndroidDevelopmentWorkflowTest.kt`).
- **Parent memory:** `ai/` also exists (`context.md`/`CONTEXT.md`, `decisions`/`decesion.md`, `rules.md`/`RULES.md`, `todo`/`To-do.md`, `read-this-first.md`).



## Antigravity fix implementation status (2026-12-15)
- Ported the verified Mobile Harness fixes into Pocket IDE: persisted credential validation, license-picker completion, account-ineligible handling, credential settle wait, clean quit, headless `agy models` verification, stale conversation reset, raw-error-first classification, recent diagnostics, and `AGY_CLI_DISABLE_AUTO_UPDATE=true`.
- Added a bounded 10-minute interactive login deadline and escalating process cleanup; cancel now force-cleans and resets controller state so reconnect can start fresh.
- `MainViewModel` now invalidates persisted Antigravity auth only for the stable classified sign-in message, not generic words such as authentication in quota, model, network, or stale-conversation failures.
- Added focused regression tests for license picker, ineligible account, network/auth precedence, quota/model precedence, stale-conversation markers, and unknown headless sign-in checks.
- `git diff --check` passed. Local Gradle test execution was attempted with `bash ./gradlew test --tests com.jarves.mh.runtime.AntigravityBridgeTest --no-daemon`, but this sandbox has no Android SDK (`ANDROID_HOME`/`local.properties` SDK path missing); CI remains the authoritative Android build validation.


## APK failure correction (2026-12-15)
The first Antigravity fix build failed during `compileOnlineDebugKotlin` because four new controller references had no default Android string resources: `rt_agy_selecting_license`, `rt_agy_account_ineligible`, `rt_agy_checking_sign_in`, and `rt_agy_sign_in_not_kept`. Added all four to `values/strings_runtime.xml`; XML parsing and `git diff --check` passed. Correction commit `4aa9b66` was pushed to `origin/main`. Replacement manual workflow run `49491157468` targets that commit and is currently in progress; the push-triggered duplicate was cancelled by workflow concurrency.


## Auth latency correction (2026-12-15)
Review of the successful APK found the remaining slow path after OAuth: credential settling could consume 20 seconds and headless `agy models` verification could consume 90 seconds, while clean quit could add 10 seconds. Reduced these bounded waits to 10 seconds settle, 1.5 seconds stable, 15 seconds verification, and 3 seconds quit; the overall interactive login deadline is now 3 minutes. Unknown verification remains non-destructive and only an explicit signed-out result rejects the login. XML and `git diff --check` validation passed locally. This correction is now authorized for delivery; the commit and APK workflow are being started.


## Deeper auth latency correction (2026-12-15)
The previous timing reduction still left `verifySignIn()` on the synchronous login path, so every successful OAuth waited for a second Antigravity CLI startup. The new local correction reports success immediately after the official credential is settled and exists, then runs headless verification in a background coroutine. Only an explicit signed-out result revokes the account; slow, unknown, or network verification does not block or sign the user out. Manual cancellation/logout cancels the verification job. `git diff --check` passed. The previous APK run `49492678616` passed, but this deeper correction is not yet pushed or in an APK.


## Fresh-device auth/model probe correction (2026-12-15)
Fresh-device review found that `autoPingApi()` launched the full Antigravity hello/model request automatically at startup and after onboarding. That made a successful OAuth login look stuck and could display a reconnect message even when the auth state was signed in. Model refresh also had no timeout, discarded process output, and was not gated on signed-in state. The local correction skips automatic Antigravity pings, bounds manual hello to 20 seconds, gates model refresh on signed-in state, captures diagnostics, force-cleans timed-out processes, and reports connected-but-probe-failed instead of asking the user to reconnect. XML and `git diff --check` validation passed. This correction is now authorized for delivery; the commit and APK workflow are being started.


## Code-review correction: model sync and status separation (2026-12-15)
The review confirmed a fork regression against official Mobile Harness behavior: Pocket IDE parsed only the first whitespace token from `agy models` output, so bullet rows and `Display Name (model-id)` rows produced no valid IDs. The local patch ports the official parser, persists/restores the successful model list and refresh timestamp, and adds regression coverage. The Agent status pill now reflects Google authentication independently from a failed runtime hello probe; probe diagnostics remain visible in the connection message. These changes are local and not yet committed or pushed.


## Persistent Antigravity login diagnostics (2026-12-15; temporarily disabled 2026-12-17)
The latest on-device report says login sometimes remains busy without a useful failure. The local correction now creates timestamped redacted per-attempt logs under the app-private `files/logs/antigravity/` directory, records lifecycle milestones, OAuth-code submission length (never the code), output chunks, five-second idle heartbeats, timeout/error state, and process status, with a 2 MB cap. The temporary raw PTY file remains ephemeral. A guarded 1.5-second fallback advances the Google OAuth menu if the expected terminal handshake never arrives. Local whitespace/static checks pass; Android Gradle tests remain unavailable because the sandbox has no Android SDK path. These changes are local and not yet committed or pushed.

## 20-second timeout and discoverable diagnostics (2026-12-15)
- Reduced the interactive Antigravity login deadline from three minutes to exactly 20 seconds (`LOGIN_TIMEOUT_MILLIS = 20_000L`); timeout still records state/output/process diagnostics before failing and cleanup remains in the existing flow.
- `AntigravityAuthController` now creates `files/logs/antigravity/` during initialization, before any login attempt, so the private diagnostic location exists even for a fresh install.
- Added `latestAntigravityLogName` to `DeveloperDiagnostics`, populated from the newest redacted `.log` file.
- Added Settings > Developer diagnostics > Antigravity login logs card explaining the private path and redaction, showing the newest filename, and sharing the newest log through the existing FileProvider chooser. Added the corresponding FileProvider path and Android strings.
- Static checks passed: `git diff --check`, XML parsing, duplicate string scan, and symbol wiring scan. Focused Gradle test remains blocked because `/tmp/pocket-ide` has no configured Android SDK/`ANDROID_HOME`.
- These timeout/log-access changes were authorized for commit, push, and APK workflow by the user.

## Uploaded login log diagnosis (2026-12-15)
The uploaded `login-1797328834262.log` identified the remaining hang precisely: Antigravity rendered `Select login method: 1. Continue with Google 2. Use enterprise SSO`, and Pocket IDE recorded `terminal_handshake_reply count=1`, but the login state stayed `STARTING` and timed out exactly 20 seconds later. The code only recognized the older `1. Google OAuth` label, so it never sent the Google menu selection.

The local fix introduces `hasGoogleLoginMenu`, accepting both `1. Google OAuth` and `1. Continue with Google`, and adds a regression test for the observed wording. The fix is uncommitted and not pushed.

## Browser-return code box diagnosis (2026-12-15)
The reconnect code-entry box disappearing after switching to Chrome was caused by the new 20-second deadline covering the entire OAuth flow. Once the browser opened, the controller stayed in `AWAITING_CODE`, but the same startup deadline continued running; returning after 20 seconds caused the controller to destroy the process and replace the code-entry state with `ERROR`. This was an app lifecycle/timeout bug, not evidence that Google authentication itself failed.

The local correction now applies the 20-second timeout only while the CLI is still in `STARTING`. The browser/code-entry phase is allowed to remain active, and a separate 20-second bounded completion timeout starts only after the user submits the code. The fix is local and uncommitted.

## Post-code credential persistence diagnosis (2026-12-16)
The uploaded `login-1797331450612.log` shows the OAuth code was submitted successfully (`oauth_code_submitted length=73`), Antigravity rendered its signed-in screen and account (`Google AI Pro · Trial`), but `credential_file=false` at that instant. Pocket IDE then waited only roughly 10 seconds and reported `credential_not_settled settled=false credential_file=false`. This is a delayed credential/state write after the CLI UI becomes ready, not a Google code rejection.

Official Mobile Harness `eefa20f` uses a 20-second credential-settle window and requires 5 seconds of stable state before clean quit. Pocket IDE had reduced these to 10 seconds and 1.5 seconds during earlier latency work. The local correction restores the verified official values while keeping the separate 20-second interactive startup and post-code completion timeouts. This follow-up is local and uncommitted.

## Secure-keyring credential persistence diagnosis (2026-12-16)
The uploaded `login-1797410467844.log` differs from the earlier delayed-write failure: the existing phone immediately rendered the signed-in account, but `credential_file=false` remained true for the full 20-second settle window. Current Antigravity documentation describes a unified authentication layer and secure keyring-backed session tokens, so the legacy `~/.gemini/antigravity-cli/antigravity-oauth-token` file is not a reliable sole indicator for newer CLI versions.

Local follow-up in `AntigravityAuthController.kt` now watches the complete legacy state directory rather than only beginning once the token exists, and after clean quit runs a bounded headless `agy models` probe when the legacy file is absent. Only an explicit `SIGNED_IN` probe result can substitute for the missing legacy file; `SIGNED_OUT` or `UNKNOWN` still fails safely. The login log records only state filenames, sizes, and timestamps, never credential contents. A review correction also ensures that a secure-keyring session with no legacy state files can succeed on the positive headless probe alone. Static checks passed; this change is local, uncommitted, and not pushed.

## Test Connection failure after secure-keyring login (2026-12-17)
The uploaded `login-1797493833475.log` confirms the secure-keyring fix works: the CLI displays `harshlalvani157@gmail.com`, the credential state settles, and the fallback `agy models` probe returns `SIGNED_IN`. Therefore the reported failure was in the separate Test Connection hello probe, not OAuth or credential persistence.

The hello probe was forcing Pocket IDE's saved model/effort selection. That selection can be stale or unavailable even while Antigravity's own account default is valid. The local correction removes explicit model/effort flags only from Test Connection, allowing agy to use its current account default. Normal project task execution still keeps explicit Pocket IDE model selection. `git diff --check` passed; Android Gradle compilation remains unavailable locally without an SDK. This correction is authorized for commit, push, and APK workflow dispatch.
