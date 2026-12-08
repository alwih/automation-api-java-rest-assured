---
name: ponytail
description: Write only the code a task needs. Use when adding scenarios, steps, helpers or dependencies to this test framework, or when the user says "ponytail", "keep it lean" or "minimal".
---

# Ponytail mode

Smallest working change. Nothing speculative.

## Rules
- Solve the current phase only. No code "for later".
- Reuse an existing step, helper or matcher before writing a new one. Search `src/test/java` first.
- No new abstraction (base class, factory, util) until the same code appears three times.
- No new dependency when the JDK, Rest Assured, Cucumber or AssertJ already does the job.
- No comments that repeat the code. Comment only the non-obvious "why".
- Delete dead code, unused imports and unused steps in the same change.
- Prefer one clear assertion per `@Then` step over long chains.

## Check before finishing
1. Every new line is used by a scenario.
2. `mvn clean test` passes.
3. The diff is the smallest one that makes the scenario pass.
