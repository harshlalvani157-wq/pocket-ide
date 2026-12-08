# Manus 1 decisions

## Inherited project decisions

- Keep Android/Kotlin/Compose as the host stack and use `MainViewModel` plus `StateFlow` for shared application state.
- Keep workspace path validation, artifact verification, cancellation, and existing Android installer/build abstractions in place.
- Do not push or commit feature work automatically; this task is an explicit exception because the user directly asked to push.

## Manus 1 session decisions

- Use a separate `ai/manus_1/` memory namespace.
- Fix first-tap expansion by treating `WorkspaceEntry.childCount` or loaded descendants as the loaded/open signal. This preserves empty-folder behavior: the first tap loads, and the second tap can collapse even when there are zero children.
- Draw tree guides with small Compose `Canvas` segments inside each depth slot rather than introducing a new tree dependency.
- Store build history in app-private JSON next to the existing current-build JSON record. Retain successful APK bytes under an app-private per-project history directory so the record survives workspace output cleanup.
- Auto-version is the next integer greater than the existing successful history entries, defaulting to 1. The optional user version is currently history/build metadata; arbitrary imported Gradle projects do not all expose a common version-property contract, so changing their compiled manifest version generically is (unsure) and was not forced into project build scripts.
- Keep the existing SAF export path for the current APK and add internal-copy deletion for history entries. Per-entry SAF export is a follow-up if the current APK export does not meet the desired history UX on-device.
