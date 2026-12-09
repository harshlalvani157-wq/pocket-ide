# Manus 1 TODO and status

## Completed

The Android dashboard collects optional build description and custom APK filename values, sanitizes retained filenames, stores descriptions in build-history JSON, and displays them in history cards. Older history records remain readable.

The modern Project Files drawer exposes Backup project beside upload. Backup mode starts with all files and folders selected, supports recursive deselection at any nesting depth, and keeps the existing safe ZIP exporter. Folder navigation remains available during AI/build activity.

The modern tree opens and closes nested folders on deterministic single taps. Reopening always refreshes the directory instead of relying on a stale loaded marker. Guide lines continue through active branches and terminate at the final descendant with a horizontal elbow.

## Validation

Focused static checks pass: `git diff --check`, strings XML parsing, and duplicate string detection. Local Gradle compilation cannot run because the sandbox lacks the Android SDK and `ANDROID_HOME`; GitHub Actions remains authoritative.

## Remaining follow-up

Commit and push this correction, start the APK workflow, and inspect its result. On-device verification should confirm nested folder loading, final-row connector elbows, Files-only hidden chrome, restored Chat/Editor/Terminal/Preview bottom navigation, menu build/history actions, default-selected backup checkboxes, and recursive folder deselection.
