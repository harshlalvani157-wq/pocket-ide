# Antigravity authentication/reconnect investigation

Date: 2026-12-15

## Scope

Investigated Pocket IDE's intermittent Antigravity login hang, later message failures, reconnect failures, and disconnect-then-permanent-reconnect failure against the official Mobile Harness history:

- Official history: https://github.com/techjarves/Mobile-Harness/commits/main
- Local reference clone: `/tmp/mobile-harness-official`
- Pocket IDE: `/tmp/pocket-ide`

No Pocket IDE source code was changed during this research pass.

## Verified official commit matrix

| Commit | Official change | Relevance |
|---|---|---|
| `0200cd6` | Initial Antigravity runtime/auth/PTTY integration | Foundational lifecycle: native process groups, PTY auth, credential ownership, headless bridge. Relevant baseline, not a bug fix by itself. |
| `aef1cf6` | Finish Antigravity tasks on protocol result | Directly relevant to “messaging stops/responds incorrectly”: terminal stream-json result is treated as terminal and the process group is stopped instead of waiting indefinitely for CLI exit. |
| `588337a` | Keep Antigravity Android builds responsive | Related runtime responsiveness; adds bounded/managed build behavior, but not an auth fix. |
| `3835e0a` | Surface Antigravity Gradle progress | Related long-running task lifecycle; prevents a valid build from appearing hung, but not an auth fix. |
| `cc82042` | Distinguish Antigravity network failures | Directly relevant to reconnect/sign-in loops. Captures recent CLI diagnostics, classifies DNS/network failures before auth text, and avoids treating transient network failure as sign-out. Adds tests for this precedence. |
| `ba8932d` | Keep Antigravity signed in after Google sign-in | Directly relevant to “login succeeds then later stops working.” Disables agy's background self-update, waits for the whole credential/state to settle, quits cleanly, verifies with headless `agy models`, and clears persisted signed-in state when the credential is actually missing. |
| `2886772` | Start a new Antigravity conversation when the saved one is invalid | Directly relevant to reconnect/message failure after a prior session. Clears the saved conversation only for confirmed invalid-project/unknown-project/trajectory errors; ordinary missing conversation IDs are already recovered by agy and are not cleared unnecessarily. |
| `eefa20f` | Fix Antigravity sign-in loop for Google AI Pro and newer models | Strongest direct match. Handles the post-OAuth license picker, prevents the picker from being mistaken for the signed-in main screen, waits for all state files to settle, reports ineligible accounts, verifies the sign-in, and prioritizes raw model/quota/ineligible errors over stale auth lines. |
| `88ebd51` | Answer the Antigravity license picker once; count only clustered failed launches | Follow-up hardening to `eefa20f`: answer the license picker exactly once because Ink repaints it; prevents a second Enter from confirming a later screen. The CrashGuard change is app-start recovery, not the Antigravity root cause. |
| `982ee55` | Recover from startup crashes/white screen | General recovery precedent only. It quarantines broken chat history and limits unhealthy-launch recovery; it is not an Antigravity authentication fix. |
| `c90659b` | Timeout-based process termination and SDK shutdown acknowledgment in DshRuntimeBridge | Non-Antigravity lifecycle precedent. Useful when designing bounded cleanup, but should not be copied blindly into Antigravity. |

The complete official Antigravity-related history search also returned `dfdec88` (runtime/CLI rollout), plus the commits above. `dfdec88` is a release/integration update, not a targeted auth/reconnect fix.

## Pocket IDE comparison findings

Pocket IDE's `AntigravityAuthController.kt` is visibly older than the official fixes:

1. It accepts `isSignedInScreen(clean)` immediately. It has no license-picker detection, no `Account ineligible` handling, no credential/state-directory settle wait, and no headless `agy models` verification before marking the account connected.
2. `beginLogin()` has no outer login timeout. If agy/PTY output stops before a terminal state, the coroutine can remain in the read loop indefinitely. This matches the reported login hang.
3. The cleanup path calls `destroy()` but does not perform bounded wait/forced cleanup of the auth process and does not make a second login attempt robust against a stale process/PTY.
4. `logout()` deletes only the token file, without the official post-logout verification strategy or a clear cancellation/cleanup barrier. It does clear Pocket's signed-in flag through the callback, but reconnect behavior is vulnerable if the old process or agy's other state remains active.
5. `AntigravityRuntimeBridge.kt` already contains some later improvements: a 90-second hello timeout, `NonCancellable` task execution, terminal-result process cleanup, recent diagnostics, and basic network classification. However, its error classifier combines raw error and diagnostic text indiscriminately, so stale auth text can mask quota/model errors. It does not contain the official raw-error-first classification from `eefa20f`.
6. The bridge does not implement `isStaleAntigravityConversation()` or clear the persisted conversation ID on confirmed invalid-project/unknown-project/trajectory errors. A saved invalid conversation can therefore fail repeatedly after reconnect.
7. `RuntimeInstaller.process()` does not currently set `AGY_CLI_DISABLE_AUTO_UPDATE=true`, while the official `ba8932d` fix says agy's background self-update can move users to an untested CLI and invalidate the post-login state flow.
8. `MainViewModel.onRuntimeEvent()` calls `invalidateSession()` whenever a failure message contains `sign-in` or `authentication`. Because the bridge can produce auth-looking messages for transient network failures or unrelated log-tail text, this is a direct mechanism for the reported “message failed -> account signed out -> reconnect never works” loop.
9. Pocket's existing test file covers parsing, command construction, and basic network-vs-auth friendly errors, but has no tests for license-picker false positives, state settling, invalid conversation reset, raw-error-first classification, or login cancellation/timeout.

## Confirmed root-cause model

The symptoms are a compound lifecycle bug rather than one isolated network issue:

- **Login hang:** unbounded interactive auth read loop plus incomplete process cancellation/cleanup.
- **Post-login sign-in loop:** the controller can mark success before agy saves its complete token/license/project state; background self-update can further change the CLI underneath the app.
- **Messaging later stops / reconnect fails:** transient network or quota/model errors can be misclassified as authentication because diagnostic text is merged without raw-error precedence; `MainViewModel` then clears the persisted account.
- **Disconnect followed by permanent reconnect failure:** stale auth process/state is not deterministically cancelled/settled, and saved invalid Antigravity conversations are not cleared on the specific errors that require a fresh conversation.

## Porting strategy (verified fixes only)

Port the behavior, not unrelated official UI/release changes:

1. Auth controller: add a bounded login lifecycle, deterministic cancellation/forced cleanup, official license-picker handling (once), ineligible-account handling, credential/state-directory settle wait, clean quit, and headless sign-in verification.
2. Runtime installer: add `AGY_CLI_DISABLE_AUTO_UPDATE=true` to every agy process environment, preserving Pocket-specific environment overrides.
3. Runtime bridge: port raw-error-first friendly error classification, network precedence, stale-conversation detection/reset, and diagnostics-based failure messages.
4. MainViewModel: only invalidate persisted auth on definitive auth failure; network/quota/model/stale-conversation failures must not clear the account. Clear the conversation ID for stale-conversation failures through the bridge callback.
5. Add focused unit tests for each official regression case and run static/build checks. Keep all changes local until explicit user authorization to commit/push.

## Evidence commands used

- `git log --all --grep='[Aa]ntigravity\|agy\|sign-in\|signed in\|conversation'`
- `git show --unified=... eefa20f ba8932d 2886772 cc82042 88ebd51`
- Source comparisons against the latest official `AntigravityAuthController.kt`, `AntigravityRuntimeBridge.kt`, `RuntimeInstaller.kt`, and `NativeSpawnProcess.kt`.
