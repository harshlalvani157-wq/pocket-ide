# Manus 1 project memory

This folder is the persistent memory for the Manus 1 agent/session working on Pocket IDE. It follows the same workflow as the parent `ai/` folder.

## Required files

- `context.md`: current project understanding and how components connect
- `decisions.md`: architecture and implementation decisions, with reasons
- `rules.md`: coding style, safety, and workflow constraints
- `todo.md`: completed work, known issues, and next tasks

## At the start of every session

1. Read this file first.
2. Read every other file in `ai/manus_1/` before acting.
3. Read the parent `ai/` memory when the task depends on project-wide architecture, rules, or backlog.
4. Briefly report the current status and next task from `todo.md`.

## While working

- Follow `rules.md` and the parent `ai/RULES.md`.
- Do not contradict `decisions.md` or the parent `ai/DECISIONS.md` without recording and explaining the change.
- Mark guesses as `(unsure)`.
- Keep secrets, credentials, signing keys, and private tokens out of memory files.
- Do not commit or push automatically. Push only after the user explicitly asks for it.

## At the end of a task or when asked to wrap up

1. Update `todo.md` with completed work, unresolved issues, and next steps.
2. Add new architecture choices and reasons to `decisions.md`.
3. Update `context.md` when the stack, structure, or important behavior changes.
4. Keep the files concise and replace stale information rather than endlessly appending.
