# Manus 1 decisions

## Inherited project decisions

- Keep Android/Kotlin/Compose as the host stack and use `MainViewModel` plus `StateFlow` for shared application state.
- Keep workspace path validation, artifact verification, cancellation, and existing Android installer/build abstractions in place.
- Do not push or commit feature work automatically; this task is an explicit exception because the user directly asked to push.

## Manus 1 session decisions

- Use a separate `ai/manus_1/` memory namespace.
- Do not infer loaded tree contents from `WorkspaceEntry.childCount`; track actual directory-load requests separately and infer loaded state from present descendants.
- Keep `loadedDirectories` as a `Set<String>` and convert filtered results back with `.toSet()` so Compose state assignments remain type-safe.
- Use explicit `expandedDirectories` rather than inverse collapsed state. This makes the first and second taps deterministic for every nesting depth, including while child loading is still in progress.
- Render each modern tree row at a fixed height and let each depth guide Canvas fill the whole row. Adjacent rows then form continuous vertical connectors, while the final depth segment draws the horizontal branch into the entry.
- Reuse `ExportSelection` for the modern drawer rather than creating a second backup-selection model. Its default-included state makes all files and folders selected when backup mode starts, and directory overrides recursively include or exclude descendants.
- Keep folder navigation independent from `fileOpsEnabled`; only mutation actions remain disabled during AI, terminal, build, or export work.
- Store each retained APK under its build ID directory so the sanitized custom filename can remain visible exactly in history without filename collisions. Legacy history JSON omits the new description field safely via `optString`.
