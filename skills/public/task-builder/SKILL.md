---
name: task-builder
description: Create or update ChannelBaseTask-based Task classes for cubeapp channels. Use when the user asks to build a TXNCODE_STEP Task (e.g., "建立 MFXHM001_010 Task"), define @TaskController routing, implement validate/handle, or produce matching RQ/RS objects following the task development guide.
---

# Task Builder

## Overview

Follow the cubeapp Task development guide to generate consistent Task classes that only orchestrate data for the frontend while delegating business logic to services/ports.

## Workflow

1. Read `references/task-dev-guide.md` for mandatory rules, checklist, and examples.
2. Confirm TXNCODE, STEP, channel, domain, and package path; derive file name and @TaskController path/tag.
3. Start from `assets/task-template.java` and replace placeholders with the concrete TXNCODE/STEP types.
4. Implement `validate()` with pure checks only; use `errorFieldMap` or throw `ActionException`.
5. Implement `handle()` to call services/ports, aggregate/format minimal RS fields, and early-return on short-circuit states.
6. Ensure BigDecimal raw values and display strings are both present where amounts are returned.
7. Apply checklist and include suggested test scenarios if asked.

## References

- `references/task-dev-guide.md` contains the full rules, naming/package conventions, and detailed examples.

## Assets

- `assets/task-template.java` provides the Task class skeleton with placeholders.
