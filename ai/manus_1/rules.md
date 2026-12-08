# Manus 1 rules

These rules mirror the parent `ai/RULES.md` and apply to work recorded by Manus 1.

## Code and UI

Use official Kotlin formatting, four-space indentation, trailing commas in multiline declarations/calls, immutable values where possible, explicit nullability, and the existing package/module boundaries. Keep Compose screens state-driven, use `collectAsStateWithLifecycle` and `rememberSaveable` appropriately, route durable behavior through `MainViewModel`, and use localized resources for user-facing text.

Keep blocking work off the main thread. Preserve edge-to-edge/insets, keyboard behavior, RTL support, theme conventions, and responsive/landscape behavior. Reuse existing Material 3 components and project colors before adding new patterns.

## Runtime and security

Use `RuntimeInstaller`, `RuntimeBridge`, `NativeSpawnProcess`, and the existing service patterns instead of ad-hoc shell launches from UI code. Preserve ARM64-only assumptions, PRoot limitations, foreground notifications, wake locks, cancellation, and cleanup. Validate workspace-relative paths and bound file reads/outputs. Never commit API keys, OAuth credentials, keystores, passwords, or generated large runtime archives.

Do not weaken HTTPS/local-network checks, artifact verification, secret redaction, package/signature validation, or Android install safeguards. External account authentication must use the official flow.

## Validation and Git

Inspect related tests before changing deterministic behavior and add focused tests where practical. Run the narrowest relevant Gradle flavor task, then broader checks when the Android SDK/NDK are available. Record environment failures separately from source failures.

Before finishing, inspect `git diff` and `git status`. Do not commit or push automatically. A push requires a fresh explicit user request. Keep both this folder and the parent `ai/` memory current when architecture or project status changes.
