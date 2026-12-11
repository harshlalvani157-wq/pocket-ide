# Manus 1 decisions

## Inherited project decisions

- Keep Android/Kotlin/Compose as the host stack and use `MainViewModel` plus `StateFlow` for shared application state.
- Keep workspace path validation, artifact verification, cancellation, and existing Android installer/build abstractions in place.
- Do not push or commit feature work automatically. The latest follow-up pass remains local until the user explicitly asks.

## Manus 1 session decisions

- Use a separate `ai/manus_1/` memory namespace.
- Do not infer loaded tree contents from `WorkspaceEntry.childCount`; folder expansion is UI state, and each expansion requests the directory contents through the ViewModel.
- Use explicit `expandedDirectories` rather than inverse collapsed state. This makes the first and second taps deterministic for every nesting depth, including while child loading is still in progress.
- Render each modern tree row at a fixed height and let each depth guide Canvas fill the whole row. Use later visible descendants to keep active branches continuous, then stop the final branch at the row center and draw its horizontal elbow into the entry.
- Do not cache a modern drawer loaded marker. Re-requesting on expansion avoids stale state preventing nested folders from opening.
- Reuse `ExportSelection` for the modern drawer rather than creating a second backup-selection model. Its default-included state makes all files and folders selected when backup mode starts, and directory overrides recursively include or exclude descendants.
- Keep folder navigation independent from `fileOpsEnabled`; only mutation actions remain disabled during AI, terminal, build, or export work.
- Store each retained APK under its build ID directory so the sanitized custom filename can remain visible exactly in history without filename collisions. Legacy history JSON omits the new description field safely via `optString`.
- Remove redundant workspace chrome only on Files instead of changing every section: the floating switcher replaces the Files bottom bar, while Chat, Editor, Terminal, and Preview retain their original navigation. Project build/history actions are separate visible buttons beside Search in the file viewer header.
- Do not let asynchronous directory responses prune modern `expandedDirectories`; only explicit user collapse removes expansion state. This avoids first-tap and nested-folder races.
- Keep destination icons semantically literal in the floating switcher: chat, folder, edit, preview, terminal, settings, and collapse. Use content descriptions even though the expanded control is icon-led.
- Remove fullscreen from the floating menu because editor fullscreen remains available in the editor header. Use the gear sheet for horizontal/vertical menu preference and choose edge-aware opening direction automatically.
- Keep project-level build/history actions beside the file search action, while leaving file edit/theme actions in their existing separate menu. Keep the open-file strip visible for one or more open files.
- Keep the floating ball inside a safe inset instead of relying on navigation-bar padding in the fullscreen workspace. Prefer the standard Compose drag detector for this small control; avoid a custom coroutine gesture loop because it caused repeated APK compile-step timeouts.
- Compute floating-ball drag limits from the live viewport rather than fixed dp constants. Pass absolute clamped positions from the ball so both the editor-hosted and workspace-hosted ball use the same screen-sized bounds.
- Accumulate drag deltas in gesture-local state initialized from the latest offset at `onDragStart`; never add a delta to a stale composition capture.
- Persist floating-ball offsets in `pocket_preferences` and restore them when `WorkspaceScreen` is recreated. Position expanded menus from measured pixel bounds, then clamp the whole surface inside the viewport instead of relying on `Alignment` plus relative offsets.
- Make the expanded menu's Close control a drag handle as well as a tap target: a tap collapses the menu, while a drag uses the latest offset and the same viewport clamps to move the ball without accidentally closing it.
- Reuse one `PocketAnimatedNavigationBar` for root and workspace navigation. Animate the pill position with a spring, cross-fade icon colors, and reveal only the selected label with fade/vertical slide so both navigation levels share the supplied interaction language.
- Keep the navigation compact and icon-led: remove labels, center one fixed oval behind the icon, suppress ripple outlines, and support long-press drag-to-section with nearest-item snapping for one-handed use. Use restrained tween easing rather than bounce.
- Use Compose's platform haptic feedback for long-press drag start and file/folder action invocation. Keep action sheets outside the platform drawer Dialog so the bottom sheet owns its own window layer and remains visible.
- Make the open-files drawer section independently collapsible; use larger white heading text and a trailing arrow to give the file list more vertical space when wrapped.
