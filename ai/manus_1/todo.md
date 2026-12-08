# Manus 1 TODO and status

## Completed

The Android dashboard now collects optional build description and custom APK filename values, sanitizes the retained filename, stores the description in build-history JSON, and displays it in history cards. Older history records remain readable. The modern Project Files drawer now exposes Backup project beside upload, with recursive file/folder checkboxes, nested folder navigation, larger guide lines, select-all/cancel/download controls, and the existing safe ZIP exporter. Folder navigation continues during AI/build activity, while mutation actions remain guarded. Concurrent directory loads merge against current state.

## Validation

Static checks pass: `git diff --check`, strings XML parsing, duplicate string detection, and required-resource checks. Local Gradle compilation cannot run because the sandbox lacks the Android SDK and `ANDROID_HOME`; GitHub Actions remains authoritative.

## Remaining follow-up

Inspect the final diff, commit with the required attribution if applicable, push the explicitly authorized changes, start the APK workflow, and inspect its result. After a successful APK action, verify on-device that backup selection can deselect nested files, folder opening remains available during an active build/agent, and custom APK filenames appear in history as expected.
