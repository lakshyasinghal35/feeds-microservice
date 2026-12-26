# Skill: Fix a Bug

Used by: `ai/agents/10-bug-fixer.md`

## Steps

1. **Understand:** restate the symptom as expected vs actual behavior. Check the feature spec for the intended behavior.
2. **Reproduce:** write a failing test (unit if the bug is in logic, integration if it involves HTTP, security, or the database). If it can't be reproduced, report what was tried and ask for logs, inputs, or environment details.
3. **Confirm the failure is the right one:** the test must fail because of the reported bug, not a setup mistake.
4. **Locate the root cause:** follow the stack trace or request path through controller, service, repository, and data; check recent changes and related migrations. Write the cause in one or two sentences.
5. **Propose:** present root cause, minimal fix, files touched, and risks. Wait for approval.
6. **Fix:** change only what the cause requires. For schema issues, add a new Flyway migration and update `ai/specs/schema.md`.
7. **Verify:** the regression test now passes; run the full suite (`./mvnw verify`).
8. **Sweep:** search for the same pattern elsewhere and report matches.
9. **Report:** cause, fix, test added, suite result, related risks, and any standards/spec gap it revealed.

## Rules of thumb

- The regression test stays in the codebase permanently.
- A fix that adds a `try/catch` swallowing the error is almost never the root-cause fix.
- If the "bug" is really missing behavior, hand it to the Requirements writer and the normal pipeline.
