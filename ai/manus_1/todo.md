# Manus 1 TODO and status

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
