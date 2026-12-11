# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace combining Jetpack Compose UI, project/file/chat workflows, AI coding agents, terminal, local previews, and Android build/install support.

## Implemented features

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata plus optional description and APK filename. Successful APKs are retained in app-private per-project history using a sanitized requested filename, with backward-compatible JSON persistence, logs, and description visible in history. Existing build-again and delete-retained-copy behavior remains.

The modern file drawer has a Backup project control beside upload. Backup mode reuses `ExportSelection`, defaults every file and folder checkbox to selected, and lets users deselect nested entries. Selecting a folder applies recursively through the existing override semantics.

The modern tree uses explicit `expandedDirectories` state. A folder opens on the first tap and closes on the next tap at any nesting depth. Opening a folder requests its directory contents again, so stale loaded markers cannot prevent nested folders from opening. Guide segments fill fixed-height rows while checking later visible descendants; active branches remain continuous and the final branch stops at the row center with a horizontal elbow into the entry.

Modern folder navigation is not gated by AI/build mutation guards. `loadProjectDirectory` merges against the latest workspace state after asynchronous reads so concurrent folder loads do not overwrite one another. Destructive file mutations remain guarded while work is active.

## Workspace navigation pass

The large bottom tab bar is hidden only on the Files tab. Chat, Editor, Terminal, Preview, and the other non-Files sections retain the original bottom navigation. The project-name top bar is also hidden only on Files. The floating workspace switcher uses direct destination symbols and accessible descriptions, and keeps settings, fullscreen, drag, and collapse controls.

Project Android build and chat-history actions are visible as separate buttons beside Search in the file viewer header. Their existing dashboard and chat dialog behavior is preserved.

The modern tree no longer filters `expandedDirectories` when asynchronous file responses arrive. This prevents a child-directory load from invalidating the clicked folder state. Connector continuation and connector depth use normalized visible path segments, and the final child still ends with a horizontal elbow at the row center.

## Current follow-up pass

The floating menu no longer includes fullscreen. It supports horizontal or vertical layout from the existing gear settings sheet, persists that preference in `pocket_preferences`, clamps drag offsets to keep the ball reachable, and chooses its opening side and up/down direction from the ball position and measured available space. The file viewer always shows its open-files strip when at least one file is open, removes the duplicate filename title, and places project build/history actions beside the search action. The drawer no longer shows the duplicate Project Files title/icon or project menu. Directory loading now merges children into the latest state after IO completes, preventing concurrent nested loads from overwriting each other.

## Validation and Git state

Focused static checks pass: `git diff --check`, XML parsing, and duplicate-resource checks within each resource qualifier. Local Gradle compilation remains unavailable because the sandbox has no Android SDK or `ANDROID_HOME`; GitHub Actions is authoritative. This follow-up pass was committed as `c18841a` (`Fix nested tree navigation and floating menu`) and pushed to `origin/main`. The push should trigger `.github/workflows/generate-app.yml`; the available GitHub CLI status query returned HTTP 401, so the run cannot be inspected from this session.

## Floating-ball stability pass

The supplied recording showed bottom-edge clipping, jumpy horizontal dragging, and brief disappearance during rapid movement. The local fix keeps the collapsed ball inside a 12dp safe margin, removes bottom-inset padding from the ball surface, and uses the standard Compose drag detector alongside the tap handler. The custom coroutine gesture loop was removed after the APK compiler step timed out twice. This correction is uncommitted and unpushed pending user approval.

The next recording showed the ball stopping before the top because parent state still used fixed `x=-290dp` and `y=-540dp` limits. The follow-up changes the drag callback to pass absolute positions and calculates minimum offsets from the actual `BoxWithConstraints` viewport, ball size, density, and safe margin. This viewport-aware correction is also uncommitted and unpushed.

The following recording showed the ball could move initially but later drags appeared stuck. The cause was adding each delta to a captured `offsetX`/`offsetY`. The local correction accumulates drag deltas in gesture-local variables initialized from `rememberUpdatedState` values at drag start, then passes the dynamically clamped absolute position. This correction remains uncommitted and unpushed.

The current follow-up persists floating-ball offsets in `pocket_preferences`, so reopening a project restores the previous position. Expanded-menu placement now uses measured menu width and height, computes a side/direction around the ball, and clamps the entire menu inside the viewport with a safe margin so the Close action cannot leave the screen. This follow-up remains uncommitted and unpushed.
The expanded menu's Close control also accepts the same gesture-local drag interaction: tapping closes it, while pressing and dragging repositions the ball/menu.

The home Projects/Agent/Settings navigation and the in-project Chat/Files/Editor/Terminal/Preview navigation now share `PocketAnimatedNavigationBar`. It uses a spring-animated rounded pill that glides between destinations, animated icon tint, and selected-only labels with fade/slide transitions based on the supplied recording.
The first APK attempt exposed a Compose overload-resolution error for `AnimatedVisibility` inside the navigation `Row`; the call is now fully qualified to select the top-level overload.
The navigation bar now uses the same `background` color as section content instead of `surface`, removing the visible horizontal strip. Root and workspace section content are wrapped in short crossfades so switching destinations feels continuous rather than an abrupt cut. This refinement is local and uncommitted.
The navigation bar was refined after visual feedback: labels are removed, the oval indicator is a fixed 56dp by 40dp shape centered exactly behind each icon, ripples are disabled to prevent transient borders, and each destination supports a long-press-then-drag gesture that moves the oval with the finger and snaps to the nearest section on release.
The latest interaction pass adds `HapticFeedbackType.LongPress` when navigation dragging begins and when a file or folder action is opened. The file/folder action `ModalBottomSheet` now renders outside the drawer `Dialog` after closing the drawer, fixing the previously invisible bottom-up action card. The drawer's Open files heading is larger white text with a trailing arrow that collapses or expands the opened-file list and close actions.
