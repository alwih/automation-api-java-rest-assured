---
name: ship-phase
description: Finish a development phase - run the checks, update README, make a conventional commit, push the phase branch and print the PR title and description in bash code blocks. Use when a phase is done or the user says "ship", "commit and push" or "give me the PR text".
---

# Ship a phase

## 1. Check the branch
- The branch is `feature/phase-<n>-<slug>`, not `main`. When on `main`, stop and ask.

## 2. Verify
- Run the test command of the current phase (see `CLAUDE.md` > Commands).
- All scenarios pass and Maven exits with 0. When something fails, fix it first. Never commit a red build.

## 3. Update docs
- `README.md`: stack, how to run, covered scenarios, roadmap status. Impersonal voice only (no "I", "me", "my").
- `docs/plan.md` (gitignored): mark the phase done and add a progress-log line with the date.

## 4. Commit
- Stage files by name. Never stage `target/`, `*.db`, `docs/plan.md` or secrets.
- Message: `<type>: <imperative summary in lower case>`, with `type` one of `feat fix refactor test docs chore ci`.
- Optional body: short bullet list of what changed.
- No `Co-Authored-By` trailer and no "Generated with Claude" line.

## 5. Push
- `git push -u origin <branch>`.

## 6. Hand over the PR text
Print two `bash` code blocks so the maintainer can copy them:

```bash
feat: <same summary as the main commit>
```

```bash
## Summary
<one or two sentences: what this phase adds and why>

## Changes
- <change>

## How to test
<the exact mvn command>

## Result
<n> scenarios passed locally.
```

Do not open the PR. The maintainer opens it on GitHub.
