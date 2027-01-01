# Manus 1 TODO and status

## Antigravity sign-in persistence after app restart (2026-12-17)
- [x] Identify the destructive startup check that cleared saved auth when the legacy token file was absent.
- [x] Preserve persisted signed-in state for secure keyring-backed sessions.
- [x] Keep explicit logout and definitive runtime auth failures destructive.
- [x] Validate, commit/push, and build APK workflow `50025164963`.
- [ ] Verify force-close/reopen sign-in persistence on a real device.

## Temporary diagnostic-log disablement (2026-12-17)
- [x] Gate persistent per-attempt Antigravity login log creation and writes off.
- [x] Delete previously stored app-private Antigravity login logs during controller initialization.
- [x] Preserve ephemeral PTY output, auth timeouts, credential settling, headless verification, and runtime CLI diagnostics.
- [x] Validate, commit/push, and build APK workflow `50023959349`.

## Full-app privacy-safe logging (2026-12-19)
- [x] Add centralized app-private logger with redaction, structured severity/category/timestamp/thread context, and bounded rotation.
- [x] Route existing runtime Logcat calls through the centralized logger without persisting raw prompts, commands, output, URLs, tokens, OAuth codes, or emails.
- [x] Add safe lifecycle/auth event markers and Settings diagnostics controls to share or clear the current app log.
- [x] Update FileProvider paths and default diagnostics strings for the app-wide log.
- [x] Add JVM tests for secret redaction and bounded formatted records.
- [x] Run `git diff --check`, XML parsing, and stale-symbol/direct-Log scans.
- [x] Attempt focused Gradle tests; blocked before test execution because Android SDK/`ANDROID_HOME` is unavailable in the sandbox.
- [x] Update memory after validation, commit/push as `0f77c7f`, dispatch onlineDebug workflow `50456094967`, and provide the latest already-available APK without waiting for the new run.

## Completed

The Android dashboard collects optional build description and custom APK filename values, sanitizes retained filenames, stores descriptions in build-history JSON, and displays them in history cards. Older history records remain readable.

The modern Project Files drawer exposes Backup project beside upload. Backup mode starts with all files and folders selected, supports recursive deselection at any nesting depth, and keeps the existing safe ZIP exporter. Folder navigation remains available during AI/build activity.

The modern tree opens and closes nested folders on deterministic single taps. Reopening always refreshes the directory instead of relying on a stale loaded marker. Guide lines continue through active branches and terminate at the final descendant with a horizontal elbow.

## Validation

Focused static checks pass: `git diff --check`, strings XML parsing, duplicate string detection, and Material icon dependency verification. Local Gradle compilation cannot run because the sandbox lacks the Android SDK and `ANDROID_HOME`; GitHub Actions remains authoritative.

## Remaining follow-up

The follow-up was committed and pushed after explicit user authorization. On-device verification should confirm nested folder loading, final-row connector elbows, adaptive floating-menu direction, persisted orientation, no floating fullscreen action, Files-only hidden chrome, restored Chat/Editor/Terminal/Preview bottom navigation, file-header build/history actions, one-file open strip, default-selected backup checkboxes, and recursive folder deselection.

The floating-ball stability pass is local and uncommitted. On-device verification should focus on rapid horizontal and vertical dragging, bottom-edge visibility, tap opening without accidental expansion during drag, and menu stability after repeated open/close cycles.

Also verify that the ball can reach the full safe area near all four edges on different screen sizes; fixed `-290dp` and `-540dp` limits must not return.

Verify that reopening a project restores the saved ball position. Verify that horizontal and vertical menus stay fully inside the viewport when opened from the center or near any edge, with the Close button always reachable.

Verify that tapping the expanded menu's Close control collapses it, while pressing and dragging from that same control moves the ball/menu and keeps the expanded menu usable.

Verify on-device that the root and workspace navigation pills glide to the selected item, inactive icons remain muted, labels stay absent, and Files remains reachable in the in-project bar.

Verify that labels are absent, each oval is centered behind its icon with no transient ripple border, and holding an icon for about half a second then dragging moves the oval and snaps to the nearest section.

Verify that long-pressing a file or folder produces haptic feedback and visibly opens the bottom action sheet above the closed drawer. Verify the Open files heading is white and larger, and its trailing arrow collapses and expands all open-file rows and actions.

## Antigravity auth/reconnect investigation

Research is complete and recorded in `ai/manus_1/antigravity-official-research.md`; the verified official fixes are implemented, committed, and pushed through `cb76ae9`. Remaining work is CI/device validation while preserving current Pocket behavior.

Validation scenarios to add or execute:

- Start login with no output and confirm the UI exits to a recoverable error within the chosen timeout; retry login after cancellation and confirm no old PTY/process blocks the new attempt.
- Complete Google OAuth for an account that displays the license picker. Confirm the picker is answered once, the picker itself is not treated as signed in, the full credential/state directory settles, and headless `agy models` verification is required before `SIGNED_IN`.
- Simulate/parse an ineligible account and confirm it reports a useful error without setting the account connected.
- Simulate a network/DNS failure containing stale auth text and confirm the account remains signed in and the UI reports a network problem.
- Simulate quota and unavailable-model errors with auth text in the diagnostic tail and confirm the account is not invalidated.
- Simulate each official stale-conversation error (`project associated ... no longer valid`, `references unknown project`, `trajectory not found for conversation`) and confirm the saved conversation ID is cleared so the next request uses a new project/conversation. Confirm an ordinary `conversation not found` warning is not cleared unnecessarily.
- After explicit disconnect, verify the credential is absent, any auth process is gone, the saved account and Antigravity conversations are cleared, and a fresh login can reconnect.
- Verify a successful stream-json result finishes the session even if agy keeps its input loop alive, and verify stop/timeout cleanup does not leave an orphan process.

Environment limitation remains: local Android Gradle compilation may be unavailable without Android SDK/`ANDROID_HOME`; run `git diff --check` and available focused JVM tests/static checks regardless.


## Antigravity implementation checklist (2026-12-15)
- [x] Apply official credential persistence and sign-in lifecycle fixes.
- [x] Handle Google AI Pro/new-model license picker once and reject ineligible accounts.
- [x] Add credential settle wait, clean quit, headless sign-in verification, and auto-update suppression.
- [x] Add stale-conversation reset with conservative markers.
- [x] Preserve network precedence and raw-error-first quota/model classification.
- [x] Bound login duration and force-clean canceled/failed auth processes.
- [x] Prevent MainViewModel from invalidating auth on non-definitive failures.
- [x] Add focused regression tests.
- [x] Run `git diff --check`.
- [ ] Run Android/Gradle tests in GitHub Actions because local sandbox has no Android SDK.
- [ ] Commit, push to `origin/main`, dispatch `.github/workflows/generate-app.yml`, and inspect the resulting run/artifact.


## APK retry status (2026-12-15)
- [x] Diagnose failed run `49490601946`: missing four Antigravity string resource IDs.
- [x] Add default resources, validate XML and whitespace, commit `4aa9b66`, and push.
- [x] Replacement onlineDebug workflow `49491157468` succeeded (per subsequent latency review).


## Auth latency correction (2026-12-15)
- [x] Review successful build and identify post-OAuth waits as the remaining latency source.
- [x] Reduce bounded settle, quit, verification, and total-login waits without treating network uncertainty as signed out.
- [x] Validate XML and `git diff --check`.
- [x] Push latency correction (`ef2234b`).


## Deeper auth latency correction (2026-12-15)
- [x] Identify that synchronous second-process verification remained on the critical login path.
- [x] Move headless verification to a cancellable background job after credential-backed sign-in.
- [x] Keep explicit signed-out revocation while allowing unknown/network results to remain connected.
- [x] Run `git diff --check` and verify the previous APK action passed.
- [x] Obtain authorization and push this correction (`85df540`); APK/device validation remains.


## Fresh-device model/probe correction (2026-12-15)
- [x] Identify automatic Antigravity hello after startup/onboarding as the source of fresh-device delay.
- [x] Stop automatic Antigravity probes; keep the probe manual and bounded.
- [x] Add signed-in gating, timeout, output diagnostics, and force cleanup to model sync.
- [x] Stop telling authenticated users to reconnect when only the runtime probe failed.
- [x] Validate XML and `git diff --check`.
- [x] Receive authorization to commit, push, and start a new APK build (`7ffe698`).


## Code-review correction: model sync/status (2026-12-15)
- [x] Port official Antigravity model-list parsing for bullets and parenthesized IDs.
- [x] Persist and restore the last successful Antigravity model list.
- [x] Separate signed-in account status from runtime hello-probe health in the Agent status pill.
- [x] Add parser regression coverage.
- [x] Run `git diff --check` and XML validation.
- [x] Commit and push this authorized correction (`36a10d2`); APK/device validation remains.


## Persistent Antigravity login diagnostics (2026-12-15)
- [x] Create app-private `files/logs/antigravity/` automatically.
- [x] Save redacted per-attempt login output and lifecycle milestones.
- [x] Add idle heartbeat records so silent hangs can be diagnosed.
- [x] Record OAuth submission timing without recording the code.
- [x] Add a guarded fallback for a missing terminal handshake at the login menu.
- [x] Run `git diff --check`; Gradle test attempted but blocked by missing Android SDK configuration.
- [x] Commit and push this authorized correction (`6bfec40`); later temporarily disabled (`2241e93`).

## 20-second timeout and discoverable login logs (2026-12-15)
- [x] Reduce interactive Antigravity login timeout to 20 seconds.
- [x] Create the private Antigravity log directory during controller initialization.
- [x] Show the newest redacted login log filename in Settings diagnostics.
- [x] Add a FileProvider-backed share action for the newest login log.
- [x] Add the Antigravity log directory to FileProvider paths and add localized strings.
- [x] Run `git diff --check`, XML parsing, duplicate resource detection, and symbol wiring checks.
- [x] Receive explicit authorization to commit, push, and start an APK build (`c3114b3`).

## Uploaded log follow-up (2026-12-15)
- [x] Inspect the user-provided `login-1797328834262.log`.
- [x] Confirm the terminal handshake succeeds but Google menu selection is never sent.
- [x] Support both `1. Google OAuth` and `1. Continue with Google` labels.
- [x] Add regression coverage for the current menu label.
- [x] Run `git diff --check` and confirm the uploaded log markers.
- [x] Committed and pushed as `1d31182`.

## Browser-return code box follow-up (2026-12-15)
- [x] Review the reconnect UI and controller lifecycle with `/code-reviewer` guidance.
- [x] Confirm that switching to Chrome does not itself clear Compose state; the shared controller deadline changes `AWAITING_CODE` to `ERROR` after 20 seconds.
- [x] Keep the 20-second startup timeout while allowing browser/code entry to remain active.
- [x] Add a separate bounded timeout after code submission for completion.
- [x] Committed and pushed as `c352219`.

## Post-code credential persistence follow-up (2026-12-16)
- [x] Inspect the uploaded post-code login log.
- [x] Confirm OAuth code submission and signed-in screen detection succeeded.
- [x] Identify delayed credential/state persistence as the failure stage.
- [x] Restore the official 20-second credential settle and 5-second stable-state windows.
- [x] Committed and pushed as `c96a92d`.

## Secure-keyring credential persistence follow-up (2026-12-16)
- [x] Inspect the existing-phone log showing signed-in account display with no legacy credential file.
- [x] Verify current Antigravity documentation describes unified authentication and secure keyring-backed credentials.
- [x] Make credential settling observe the whole state directory.
- [x] Fall back to a bounded headless `agy models` signed-in probe when the legacy token file is absent.
- [x] Add redacted credential-state filenames/sizes/timestamps to the per-login diagnostic log.
- [x] Correct the edge case where secure-keyring auth creates no legacy files at all.
- [x] Run `git diff --check` and strings XML parsing.
- [ ] Validate on the existing phone and inspect the new `credential_state` log line (if login logs are re-enabled).
- [ ] Diagnose the fresh-install phone's separate post-login `hi` no-response issue from runtime/message logs.
- [x] Committed and pushed as `8375afb`.

## Test Connection follow-up (2026-12-17)
- [x] Inspect `login-1797493833475.log` and confirm login plus headless auth verification succeed.
- [x] Separate authentication success from the failing Test Connection hello probe.
- [x] Stop Test Connection from forcing a possibly stale Pocket IDE model/effort.
- [x] Preserve explicit model/effort selection for normal Antigravity tasks.
- [x] Run focused static checks and `git diff --check`.
- [x] Committed and pushed as `cb76ae9`.

## Pocket editor autosave and Super Editor repair (2026-12-24)
- [x] Review the attached app log and confirm whether it contains editor evidence; it is lifecycle-only.
- [x] Diagnose autosave edit-mode exit, stale opened-file state, unreliable path switching, missing Super Editor propagation, and modern edit-capability inconsistency.
- [x] Preserve `editing = true` and update saved content/fingerprint in place after autosave.
- [x] Add direct path-based opened-file selection and synchronize active/list state for existing, new, and issue-driven opens.
- [x] Preserve per-file drafts while switching and carry active Super Editor mode to the next file.
- [x] Run `git diff --check` and callback/stale-symbol scans.
- [x] Committed and pushed as `aedebcd` (delivery authorized 2026-12-24).

## Multi-file viewport and full tracing follow-up (2026-12-24)
- [x] Preserve each open file's read-only line and editable scroll offset when switching files.
- [x] Extend privacy-safe lifecycle, navigation, and editor action tracing with stable non-reversible file keys.
- [ ] Validate the new logging and viewport changes on-device during multi-file switching.

## Editor delivery (2026-12-24)
- [x] Obtain authorization to commit and push the editor, viewport, and diagnostics changes.
- [x] Commit as `aedebcd` and push to `origin/main`.
- [x] Dispatch `onlineDebug` APK workflow `51547536996` (failed at Kotlin compilation; fixed in `1db26a8`).


## APK compile failure correction (2026-12-24)
- [x] Diagnose run `51547536996`: unsupported `LazyListState(initialFirstVisibleItemIndex = ...)` parameter.
- [x] Replace it with Compose-compatible `firstVisibleItemIndex`; `git diff --check` passes.
- [x] Commit/push correction as `1db26a8` and dispatch replacement `onlineDebug` workflow `51548067692` -> **success** (verified 2027-01-01).


## Viewport handoff race correction (2026-12-27)
- [x] Inspect attached app log; it confirms editor mode/autosave/Super Editor events but has no scroll-position records.
- [x] Diagnose zero-offset race between editable scroll tracking and read-only-to-edit handoff.
- [x] Prevent initial zero offset from blocking the line-preservation handoff; `git diff --check` passes.
- [x] Commit/push correction as `e258737` and dispatch replacement `onlineDebug` APK workflow `52081806991` -> **success** (verified 2027-01-01).
- [ ] Verify viewport preservation on a real device with the APK from run `52081806991`.

## Read-only to edit viewport jump-to-line-1 fix (2027-01-01)
- [x] Diagnose root causes in `FileViewerScreen` (`PocketDevApp.kt`): pre-layout `scrollTo` clamped by `maxValue == 0`, stale `editorOffsetByPath` blocking re-entry after cancel, inaccurate hardcoded line-height math (ignores `20.sp` / `10.dp` / wrapping), cursor stuck at `TextRange.Zero`, un-gated `readLineByPath` writes, and stale `editorValue` on initial load.
- [x] Implement `lineStartOffset()`, `enterEditMode()` (Edit + Super Editor), `onTextLayout` post-layout scroll handoff with `withFrameNanos`, target-line cursor placement, and `edit_viewport_capture` / `edit_viewport_sync` debug logging.
- [x] Verify `git diff --check` passes.
- [x] User authorized `"push"` and `"build"`: committing, pushing to `origin/main`, and dispatching `onlineDebug` APK workflow.
- [x] Verify on-device viewport handoff via `app-pcch36.log`: `edit_viewport_capture line=9` → `edit_viewport_sync line=9 visual_line=9 offset=582 max=1327`.

## Multi-file tab switch & Super Editor blank-file fixes (2027-01-01)
- [x] Inspect `app-pcch36.log` (lines 1067–1131): confirmed repeated `file_selected` keeping same `previous_key` (`1121–1126`) and `carry_edit=true` new file staying blank until cancel+re-enter (`1108–1115`).
- [x] Add `activateOpenedFile()` in `MainViewModel.kt` and call it from `selectOpenedFile()` and `openFile(existing)`.
- [x] Fix `editorValue` sync guard in `PocketDevApp.kt` from `!file.editing` to `!file.loading` (keeping `!file.dirty`).
- [x] Verify `git diff --check` passes.
- [x] User authorized push and APK build: committing, landing on `main`, and triggering `onlineDebug` workflow.
- [ ] Verify both fixes on-device.

## Multi-feature upgrade (2027-01-01)
- [x] Implement Projects search button & inline filter field.
- [x] Implement Telegram-style user-created categories (create/rename/delete/assign/filter).
- [x] Implement custom project logo picker (downscaled PNG, remove option, cleanup on delete).
- [x] Implement HSV project card color picker dialog (hex input, spectrum canvas, brightness slider, gradient card).
- [x] Implement long-press `ModalBottomSheet` on project cards mirroring Files drawer style.
- [x] Implement Chat model selector `Usage & limits` card (5h/7d local rolling counts + DeepSeek balance).
- [x] Guard automatic model sync to cold start only (`startupModelSyncDone`).
- [x] Update `cancelFileEdit()` to exit edit mode across all open files without closing them.
- [x] Replace long-press drag with instant horizontal drag in `PocketAnimatedNavigationBar`.
- [x] Verify `git diff --check` and XML validation (180 strings, 0 duplicates).
- [x] User authorized push and APK build (keeping current usage card design first; reference screenshot saved as `photo-20270101-140045-20149l.jpg`).
- [ ] Verify all 9 features on-device.
