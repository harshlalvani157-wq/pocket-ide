# Architecture and decisions

The items below are based on code and build configuration. Reasons marked “(unsure)” are inferred rather than explicitly recorded by the project.

## Platform and UI

- Android is the host platform, with Kotlin and Jetpack Compose/Material 3 as the primary UI stack. This gives one declarative UI for onboarding, workspace, terminal, settings, and responsive layouts (reason inferred: modern Android UI and state-driven screens; unsure).
- `MainViewModel` is the central orchestration/state owner and exposes `StateFlow`. Screens receive state and callbacks rather than owning application workflows (reason inferred: lifecycle-safe shared state across Compose screens; unsure).
- The app uses `MainActivity` plus Compose rather than multiple activities for the main product workflow. System activities remain responsible for file picking, browser login, package installation, and settings.
- The app supports multiple locales through Android resources and an in-app language layer. RTL layout direction is applied from the localized context.

## Runtime and process execution

- The Linux development environment is a private Ubuntu/PRoot userspace rather than a VM or root-based environment. PRoot is explicitly not treated as a hardened security boundary.
- A native C/JNI launcher (`pocketspawn`) is used instead of ordinary Java `ProcessBuilder` for runtime processes. It supports process control, output capture, optional pseudo-terminal behavior, and integration with the bundled PRoot executable (reason inferred: Android/PRoot process and PTY requirements; unsure).
- Native output is restricted to `arm64-v8a`; CMake fails for other ABIs. This matches the runtime bundle and ARM64 device scope.
- Long-running setup and agent work use Android foreground services, notifications, and wake locks. Progress is persisted so setup can be resumed/reconstructed after service/process interruption.
- Agent integrations use a shared `RuntimeBridge` contract plus an `AgentRegistry`. Claude Code, DeepSeek Harness, and Antigravity have separate bridges while the UI consumes common runtime events. This keeps agent-specific CLI behavior out of the shared UI.

## Persistence and security

- Lightweight settings and indexes use `SharedPreferences` with JSON strings; larger chat data is stored as JSON files under app-private storage. This avoids introducing a database dependency (inferred; unsure).
- API keys/tokens are encrypted with an Android Keystore AES-GCM key. Multiple named keys per provider and an active key are supported.
- Workspace paths are validated and normalized before file operations; runtime-internal files are filtered from user-visible changes. This is a deliberate defense against path traversal and accidental edits (observed behavior; exact threat model rationale is inferred).
- Preview/code-server traffic is loopback-oriented. `LocalNetwork` allows plain HTTP only for local/private/link-local/Tailscale-like hosts; public endpoints require HTTPS.
- Secrets, signing values, and test secrets are expected outside Git. `test-secrets.properties`, keystores, and generated artifacts are ignored.

## Provider and agent integrations

- Provider configuration is modeled separately from agent kind. Provider protocols include Claude login, Anthropic-compatible, OpenRouter, and OpenAI-compatible variants.
- Provider model discovery and validation are implemented with `HttpURLConnection`/JSON rather than a heavyweight HTTP SDK (reason inferred: small dependency footprint and direct control; unsure).
- OpenAI-style providers are adapted through local gateways when the selected agent expects an Anthropic-compatible interface. OpenRouter routing preferences are also handled by a local gateway.
- Antigravity authentication is delegated to its official CLI flow and the system browser; the app does not embed Google authentication in a WebView (explicitly documented choice).

## Build and distribution

- The module has `online` and `offline` runtime-delivery flavors. Online builds download assets; offline builds package selected runtime bundles through Gradle sync tasks.
- Play builds can switch target SDK to 36 and require external upload-signing values. Direct APK builds retain target SDK 28 according to comments, preserving the proven runtime path (the compatibility trade-off is explicit; whether it remains the intended long-term policy is unsure).
- Release shrinking is disabled in `proguard-rules.pro`, likely because native/runtime packaging and reflection need stability (reason inferred; unsure).
- Runtime archive checksums and app-update APK checks are performed before extraction/install. This protects against corrupted or mismatched artifacts but does not make the PRoot environment a security sandbox.

## Testing approach

- Tests are JVM unit tests focused on deterministic helpers, parsers, bridge protocols, routing, compatibility, Android workflow logic, memory bounds, and diagnostics. There are no obvious instrumented/UI test files in the tracked inventory (observed).
- The repository relies on Gradle product-flavor task names such as `testOnlineDebugUnitTest`; generic README commands may not exactly match the current flavor configuration.
