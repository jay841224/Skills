---
name: task-builder
description: Create empty Java scaffolding for a TXNCODE_STEP Task and matching Request/Response classes. Use when the user asks to generate a new Task skeleton only (for example, "建立 MFXHM001_010 Task"), choose where files should be created, and avoid adding business logic.
---

# Task Builder

## Goal

Generate three empty classes with placeholders replaced:

- `{{TXNCODE}}_{{STEP}}.java` (Task)
- `{{TXNCODE}}_{{STEP}}_Rq.java` (Request)
- `{{TXNCODE}}_{{STEP}}_Rs.java` (Response)

## Inputs

- `TXNCODE` (e.g. `MFXHM001`)
- `STEP` (e.g. `010`)
- package path
- output directory path for new files
- task description for `@TaskController`

## Workflow

1. Confirm `TXNCODE`, `STEP`, package path, and output directory path; ask for missing values before generating files.
2. Replace placeholders in `assets/task-template.java`.
3. Replace placeholders in `assets/task-rq-template.java`.
4. Replace placeholders in `assets/task-rs-template.java`.
5. Write all generated files to the confirmed output directory path.
6. Output only empty scaffolding; do not add service calls, validation rules, business logic, or mapping logic unless explicitly requested.

## Assets

- `assets/task-template.java`
- `assets/task-rq-template.java`
- `assets/task-rs-template.java`
