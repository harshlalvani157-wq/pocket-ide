

## Antigravity fix implementation status (2026-12-15)
- Ported the verified Mobile Harness fixes into Pocket IDE: persisted credential validation, license-picker completion, account-ineligible handling, credential settle wait, clean quit, headless `agy models` verification, stale conversation reset, raw-error-first classification, recent diagnostics, and `AGY_CLI_DISABLE_AUTO_UPDATE=true`.
- Added a bounded 10-minute interactive login deadline and escalating process cleanup; cancel now force-cleans and resets controller state so reconnect can start fresh.
- `MainViewModel` now invalidates persisted Antigravity auth only for the stable classified sign-in message, not generic words such as authentication in quota, model, network, or stale-conversation failures.
- Added focused regression tests for license picker, ineligible account, network/auth precedence, quota/model precedence, stale-conversation markers, and unknown headless sign-in checks.
- `git diff --check` passed. Local Gradle test execution was attempted with `bash ./gradlew test --tests com.jarves.mh.runtime.AntigravityBridgeTest --no-daemon`, but this sandbox has no Android SDK (`ANDROID_HOME`/`local.properties` SDK path missing); CI remains the authoritative Android build validation.
