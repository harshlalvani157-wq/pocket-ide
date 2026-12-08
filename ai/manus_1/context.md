# Manus 1 context: Pocket IDE

## Current project

Pocket IDE is an Android mobile development workspace combining Jetpack Compose UI, project/file/chat workflows, AI coding agents, terminal, local previews, and Android build/install support.

## Implemented features

The Android dashboard uses History, Build, and Health order. Build actions prompt for optional version/name metadata plus optional description and APK filename. Successful APKs are retained in app-private per-project history using a sanitized requested filename, with backward-compatible JSON persistence, logs, and description visible in history. Existing build-again and delete-retained-copy behavior remains.

The modern file drawer has a Backup project control beside upload. Backup mode reuses `ExportSelection`, defaults every file and folder checkbox to selected, and lets users deselect nested entries. Selecting a folder applies recursively through the existing override semantics.

The modern tree now uses explicit `expandedDirectories` state. A folder opens on the first tap, loads its children once, and closes on the next tap even while loading. Nested folders use the same rule. Tree rows are fixed to one continuous 48dp rhythm, and each guide segment fills the complete row with a stronger 2dp connector so vertical lines continue across sibling and child rows instead of breaking in the middle.

Modern folder navigation is not gated by AI/build mutation guards. `loadProjectDirectory` merges against the latest workspace state after asynchronous reads so concurrent folder loads do not overwrite one another. Destructive file mutations remain guarded while work is active.

## Validation and Git state

Focused static checks pass: `git diff --check`, XML parsing, and duplicate-resource checks. Local Gradle compilation remains unavailable because the sandbox has no Android SDK or `ANDROID_HOME`; GitHub Actions is authoritative. The prior feature commit and APK action succeeded; this focused correction is pending commit and push.
