# Manus 1 decisions

## Inherited project decisions

- Keep Android/Kotlin/Compose as the host stack and use `MainViewModel` plus `StateFlow` for shared application state.
- Keep workspace path validation, artifact verification, cancellation, and existing Android installer/build abstractions in place.
- Do not push or commit feature work automatically; this task is an explicit exception because the user directly asked to push.

## Manus 1 session decisions

- Use a separate `ai/manus_1/` memory namespace.
- Fix first-tap expansion by treating `WorkspaceEntry.childCount` or loaded descendants as the loaded/open signal.
- Draw tree guides with small Compose `Canvas` segments inside each depth slot.
- Resolve all `@Composable` values, including `MaterialTheme` colors, outside Canvas draw lambdas. Canvas callbacks are drawing scopes, not composable scopes.
- Store build history in app-private JSON with retained APK bytes under a per-project history directory.
- Auto-version is the next integer greater than existing successful history entries, defaulting to 1. The optional version is currently history/build metadata because arbitrary imported Gradle projects do not share a common version-property contract (unsure).
- Validate uniqueness of newly added string resources before pushing Android resource fixes.
