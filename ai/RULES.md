# Coding rules and conventions

These rules are observed from the existing codebase. If a future change needs to break one, explain why first.

## Kotlin and formatting

- Use Kotlin with official Kotlin formatting (`kotlin.code.style=official`), four-space indentation, trailing commas in multiline declarations/calls, and descriptive names.
- Keep package names under `com.jarves.mh` and place files by responsibility: `data`, `model`, `network`, `runtime`, `ui`, `ui.theme`, and `update`.
- Prefer immutable `val`, data classes, sealed interfaces/classes, enums, and small private helpers. Use `runCatching` at external/file/parsing boundaries where the surrounding code follows that pattern.
- Preserve explicit nullability and avoid swallowing errors without a user-facing or diagnostic fallback.
- Keep secrets out of logs, UI diagnostics, committed files, and exception text. Redact bearer tokens/API-key-like values before displaying provider responses.

## Compose/UI

- Use Material 3 and existing theme colors/components. Follow the established state pattern: `collectAsStateWithLifecycle`, `rememberSaveable` for UI state that should survive recreation, and callbacks into `MainViewModel` for durable operations.
- Respect localized resources rather than hard-coding user-facing strings in new UI. Add strings to the appropriate base/localized resource files when changing visible copy.
- Preserve RTL support, edge-to-edge/insets handling, keyboard behavior, and landscape/responsive behavior.
- Keep long-running or blocking work off the main thread; use the existing coroutine/service patterns.

## Runtime and file safety

- Do not assume non-ARM64 support: native CMake and runtime assets are intentionally ARM64-only.
- Use `RuntimeInstaller`, the relevant `RuntimeBridge`, and `NativeSpawnProcess` abstractions rather than launching ad-hoc shell processes from UI code.
- Use foreground-service reporting and wake-lock conventions for long-running setup/build/agent work. Ensure stop/cancel/error paths release resources.
- Validate workspace-relative paths through the existing safe-path helpers. Do not allow `..`, absolute escapes, or unbounded file reads/outputs.
- Treat PRoot as convenience isolation, not a hardened security boundary; do not describe untrusted code execution as secure sandboxing.
- Preserve checksum/signature/package/version validation for runtime and APK artifacts. Never commit signing keys, API credentials, or generated large runtime archives.

## Provider/agent behavior

- Extend `AgentDriver`/`RuntimeBridge` and shared `RuntimeEvent` contracts when adding an agent; avoid coupling common Compose code to a concrete CLI.
- Preserve provider-specific protocol handling and model/environment configuration. Do not assume all providers support the same streaming, tools, token counting, or reasoning features.
- Keep local HTTP exceptions limited to local/private hosts according to `LocalNetwork`; public APIs should use HTTPS.
- Use official authentication flows for external agent accounts and avoid scraping or embedding login pages.

## Validation workflow

- Before changing behavior, inspect the related tests and add/update a focused unit test for deterministic parsing, routing, path, compatibility, or state logic where practical.
- Run the narrowest relevant Gradle flavor task, then broader tests/lint when dependencies and SDKs are available.
- Check `git diff` and `git status` before finishing. Do not commit or push automatically; pushing requires explicit user instruction.
- Keep project-memory files under `ai/` current when architecture, decisions, rules, or TODO status changes.
