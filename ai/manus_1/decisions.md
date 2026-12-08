# Manus 1 decisions

## Inherited project decisions

- Keep Android/Kotlin/Compose as the host stack and use `MainViewModel` plus `StateFlow` for shared application state.
- Keep workspace path validation, artifact verification, cancellation, and existing Android installer/build abstractions in place.
- Do not push or commit feature work automatically; this task is an explicit exception because the user directly asked to push.

## Manus 1 session decisions

- Use a separate `ai/manus_1/` memory namespace.
- Do not infer loaded tree contents from `WorkspaceEntry.childCount`; that value is asynchronous metadata used for counts. Track actual directory-load requests separately in the modern tree UI and also infer loaded state from present descendants.
- When a folder is collapsed and reopened, request its directory again. When the tree is manually refreshed, clear loaded/collapsed UI markers so stale state cannot block loading.
- Draw tree guides with small Compose `Canvas` segments inside each depth slot, resolving all `@Composable` theme values outside Canvas callbacks.
- Store build history in app-private JSON with retained APK bytes under a per-project history directory.
- Auto-version is the next integer greater than existing successful history entries, defaulting to 1. The optional version is currently history/build metadata because arbitrary imported Gradle projects do not share a common version-property contract (unsure).
