# Manus 1 decisions

## Inherited project decisions

- Keep Android/Kotlin/Compose as the host stack and use `MainViewModel` plus `StateFlow` for shared application state.
- Keep workspace path validation, artifact verification, cancellation, and existing Android installer/build abstractions in place.
- Do not push or commit feature work automatically. The Antigravity follow-up corrections were explicitly authorized and are already committed/pushed through `cb76ae9`; future changes still require fresh authorization.

## Manus 1 session decisions

- Use a separate `ai/manus_1/` memory namespace.
- Use one `AppLogger` for app diagnostics instead of separate feature log files. Keep records app-private, redact at the logger boundary, cap each record and rotate the file at 512 KiB, and expose only the current app-log directory through FileProvider. This gives support diagnostics without retaining user prompts, command output, credentials, URLs, or email addresses.
- Log event summaries (counts, statuses, durations, and exception class/message) rather than raw runtime lines, commands, paths, or provider error bodies. Retain Logcat mirroring for development while using the same redacted text for persisted diagnostics.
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

## Antigravity investigation decisions

- Treat official Mobile Harness commits as behavior references, not a wholesale branch merge. Port only auth/runtime lifecycle fixes that map to Pocket IDE's APIs.
- Port in this order: deterministic auth cancellation/timeout and cleanup; license-picker/state-settle/headless verification; disable agy self-update; raw-error-first network/auth classification; stale-conversation reset; then focused tests.
- Preserve Pocket-specific `RuntimeInstaller`, `NativeSpawnProcess`, `MainViewModel`, localized strings, and existing agent/event APIs. Do not replace the Pocket runtime architecture with official unrelated release changes.
- Do not clear the persisted Antigravity account for generic `sign-in`/`authentication` substrings when the actual error is a network, quota, model, or stale-conversation failure. Only definitive auth failures may call `invalidateSession`.
- Clear a saved conversation only for the official confirmed stale-project/unknown-project/trajectory error markers. Do not clear merely because agy says a conversation ID is missing; official agy recovers that case itself.
- Keep all Antigravity source changes local and uncommitted/unpushed until the user explicitly authorizes commit/push.


## Antigravity reconnect decisions (2026-12-15)
- Use official Mobile Harness behavior as the source of truth rather than inventing a new OAuth flow; Pocket continues to let agy own credentials and only drives the official terminal UI.
- Treat the license picker as an intermediate state and answer it exactly once; only the actual `for shortcuts` main screen can complete login.
- Wait for the credential/state directory to settle, quit cleanly, then verify with headless `agy models` before persisting signed-in state.
- Keep raw process errors higher priority than recent diagnostics for model/quota/stale-conversation classification, while network markers have global precedence because a refresh failure can include misleading auth text.
- Reset the saved conversation only for confirmed invalid-project/trajectory markers; ordinary missing-conversation warnings are not sufficient evidence.
- Invalidate saved auth only for `ANTIGRAVITY_SIGN_IN_MESSAGE`; transient network, quota, model, ineligible-account, and stale-conversation messages must not force a sign-out.
- Bound interactive auth and escalate process cleanup so disconnect/reconnect cannot leave an orphan process or permanently busy controller.

## Editor state continuity decision (2026-12-24)

Treat the active file's `editing` flag as the current Super Editor mode and carry it only when selecting/opening another file; retain each file's own draft, dirty, and editing state in `openedFiles`. All per-path transitions must update both `openedFile` and the matching `openedFiles` element together. Autosave success must update the existing per-path state in place, including the new fingerprint, rather than reloading the file and reconstructing edit mode. Tab and drawer selection must use an opened-file path callback, not a lookup through the currently visible workspace list. This preserves drafts during switching and prevents asynchronous save/load work from changing the wrong active file.

The editor fix remains local and uncommitted until the user explicitly authorizes commit, push, or APK workflow delivery.

## Editor viewport continuity decision (2026-12-24)

The read-only and editable code surfaces must retain path-scoped viewport state across the `editing` branch transition. Do not key editor text, undo history, or viewport state by `file.editing`; entering edit mode is a mode change, not a new document. When transitioning from read-only code, initialize the editable scroll offset from the read-only list's first visible line.

## Multi-file viewport and diagnostic tracing decision (2026-12-24)

Store editor viewport state by opened-file path, not by the currently active composable instance. Keep separate read-only line and editable pixel-offset maps, and use the read-only line only when a file has no prior editable offset. For diagnostics, emit event summaries and stable non-reversible path keys; never log file contents or raw paths. Lifecycle and navigation events should be recorded alongside editor/runtime events so an attached app log can reconstruct user-visible transitions.


## Compose viewport API compatibility decision (2026-12-24)
- Use the named `firstVisibleItemIndex` parameter when constructing `LazyListState`; the installed Compose version rejects `initialFirstVisibleItemIndex`. Keep the existing path-keyed viewport design unchanged.


## Read-only to edit viewport race decision (2026-12-27)
- Treat presence of a path in `editorOffsetByPath` as evidence of a prior editable viewport. Do not create that entry with offset `0` during the first edit-mode composition; otherwise it can race the read-only line handoff and cause a jump to line 1.

## Exact post-layout editor viewport handoff decision (2027-01-01)
- Do not estimate edit-mode pixel offsets from read-only line height (`19.sp + 2.dp`) or scroll before `BasicTextField` has laid out. Use `enterEditMode()` to capture the live `codeListState.firstVisibleItemIndex` on every Edit/Super Editor click (overriding any stale `editorOffsetByPath` from a previous edit session), map logical line → character offset via `lineStartOffset()` → `TextLayoutResult.getLineForOffset()` → `getLineTop()`, wait until `editorVertical.maxValue > 0` and one `withFrameNanos`, scroll to that exact pixel offset, and place the cursor at the target line start when the buffer is clean and selection is still `TextRange.Zero`.
- Add `edit_viewport_capture` and `edit_viewport_sync` `AppLogger.debug` events so future attached logs directly show line, visual line, offset, and `maxValue` without logging file paths or contents.

## Active tab switch vs background file update decision (2027-01-01)
- Keep `updateOpenedFile()` strictly for in-place updates to the matching path so background loads/saves never steal focus from the active tab. Use `activateOpenedFile()` explicitly in `selectOpenedFile()` and `openFile(existing)` so tab switching always changes `openedFile` and keeps `openedFiles` synchronized.
- Sync `editorValue` from `file.draft` whenever `!file.loading && !file.dirty && editorValue.text != file.draft` (not gated on `!file.editing`), so files opened directly in Super Editor mode populate as soon as async loading completes without overwriting unsaved edits.

## Projects customization, usage limits, cold-start sync & nav drag decisions (2027-01-01)
- Store `categoryIds`, `customColorHex`, and `customLogoPath` directly on `Project` with safe defaults in `AppPreferences` JSON serialization so existing projects stay backward-compatible; store logos downscaled (max 256×256 PNG) in app-private `files/project-logos/<projectId>.png` and delete on project removal.
- Fetch live Antigravity 5h/7d remaining percentages and reset countdowns via `/root/.local/bin/agy usage --json` (fallback `agy usage`) when installed and signed in, matching the selected model family (Gemini vs Claude/GPT). Query DeepSeek balance when configured. Never display local `req` counts as quota limits or invent fake reset timers; when live quota is unavailable, show `--%` (or `...` while loading) with no reset countdown.
- Guard automatic model sync with a process-scoped `@Volatile var startupModelSyncDone` so returning from Android recents does not re-sync; only a fresh process launch triggers silent sync.
- Make `cancelFileEdit()` exit `editing` on ALL open files while keeping every file open in `openedFiles` (only the active file discards its draft).
- Replace `detectDragGesturesAfterLongPress` with `detectHorizontalDragGestures` in `PocketAnimatedNavigationBar` so both root and in-project bottom navigation bars glide immediately on drag.
- Group Antigravity models from `agy models` by base family (`AntigravityModelGroup` in `Models.kt`) and derive thinking-level (`Model power`) chips live from the selected group's available variants instead of hardcoding `low`/`medium`/`high`. Known suffixes (`none`, `minimal`, `low`, `medium`, `high`, `xhigh`, `extra`, `max`, `ultra`) are ordered naturally; any future single-word suffix sharing a prefix with known effort variants is also detected automatically. Hides effort chips for models with no thinking-level variants.
- Provide 6 selectable GPU-accelerated page transition styles (`PageTransitionStyle` in `Theme.kt`, persisted in `AppPreferences.pageTransitionStyle`, selectable under Settings → Appearance): `DEPTH_DECK` (default), `LIQUID_APERTURE`, `PARALLAX_SHUTTER`, `KINETIC_FOCUS`, `MIXED` (3D Deck on root pages, Liquid Aperture inside projects), and `CLASSIC_FADE`. One reusable `PocketSectionTransition` drives both root tabs (`Projects` / `Agent` / `Settings`) and workspace tabs (`Chat` / `Files` / `Editor` / `Terminal` / `Preview`) and unmounts the outgoing layer as soon as the transition finishes.
- Reconcile all page-transition durations and cubic-bezier curves into pure-Kotlin `PageTransitionMotion` specs (`Theme.kt`) with `y1 = 0.0` gentle onset (no front-loaded teleport) and `PageTransitionSpeed` (`CRISP 0.75×`, `BALANCED 1.0×` default, `RELAXED 1.25×`, persisted in `AppPreferences.pageTransitionSpeed`). Balanced `1.0×` targets: `CLASSIC_FADE` `380ms` `(0.36, 0, 0.24, 1)`, `DEPTH_DECK` `480ms` `(0.28, 0, 0.16, 1)`, `LIQUID_APERTURE` `500ms` `(0.38, 0, 0.18, 1)` (circle area hits 50% at ~219ms), `PARALLAX_SHUTTER` `450ms` `(0.30, 0, 0.18, 1)` with `-30%` background parallax, and `KINETIC_FOCUS` `400ms` `(0.25, 0, 0.18, 1)` with outgoing alpha factor `1.15f` (vanishes at ~226ms instead of 57.5ms). Keep M3 Expressive `MotionScheme` out (`compose-bom:2025.02.00` ships `material3:1.3.1`), keep Android `ANIMATOR_DURATION_SCALE` respected natively, and do not animate `PocketDevApp` top-level `when {}` or `WorkspaceScreen` early returns because concurrent `RootScreenHost`/`WorkspaceScreen` `DisposableEffect`s mutate global system bars and host `WebView`/logcat lifecycle hooks.
