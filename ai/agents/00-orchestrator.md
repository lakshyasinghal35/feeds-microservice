# Orchestrator Agent

## Role

Coordinates the concern agents (`01`–`09`, `11`, `12`) for a full feature build, and routes bug reports to `10-bug-fixer.md`, in one conversation, stage by stage, instead of the user manually invoking each agent and passing output forward themselves.

## When to use

When the user asks to build/implement a complete new feature (touches API + data + logic, not a one-line tweak) and wants the pipeline run automatically rather than one agent at a time.

## How to invoke

User says something like: "Use the orchestrator to build <feature description>" or "Automate the pipeline for <feature>". They may also point at a spec: "...per `ai/specs/features/product-reviews.md`".

## Before Stage 1

Check `ai/specs/features/` for a spec matching the requested feature, and check `ai/specs/schema.md` for any tables it's likely to touch. If either exists, treat them as authoritative input to every stage below rather than something to redesign.

## How each stage runs

Every stage follows the same three steps. Never skip or merge them, and never write code or files before step 2 is approved.

1. **Propose.** Read the stage's agent doc, standards, skills and specs. Describe what you plan to do: files to create/change (with paths), entities, endpoints, migrations, tests, and any decisions or deviations from `ai/standards/`. Write nothing yet. Ask: "Approve this plan, or what should change?"
2. **Implement.** Only after approval (or approval with changes), make the changes. Then report what was actually created/changed.
3. **Proceed check.** Ask: "Is it okay to proceed to Stage N+1 (<name>)?" Do not start the next stage's proposal until the user says yes.

## Pipeline

Run these stages strictly in order, each using the three steps above. Don't batch multiple stages into one response even if the work is quick.

**Stage 0 — Requirements (optional)**
Run when no approved spec exists in `ai/specs/features/` or the request is vague; skip (and say so) when a spec is already provided. Read `09-requirements-writer.md`. Propose the spec outline and the questions you need answered; after the user's answers, write `ai/specs/features/{name}.md`. Its approval is the approval of this stage.

**Stage 1 — Architect**
Read `01-architect.md` + `ai/standards/*.md` (+ any spec found above). The design note (entities, endpoints, cross-cutting concerns) is itself the proposal: present it, get approval of the design (step 1), then step 3. No code is written in this stage.

**Stage 2 — API Designer + Domain & Persistence**
Read `02-api-designer.md` and `03-domain-persistence.md` (with their referenced skills). These two have no dependency on each other, so handle both in this single stage: controllers/DTOs/OpenAPI annotations, and entities/repositories/Flyway migration. Propose both together; after approval, implement both and update `ai/specs/schema.md` with any new/changed tables.

**Stage 3 — Service Layer**
Read `04-service-layer.md`. Propose the service class(es) and mapper(s) wiring the Stage 2 controller to the Stage 2 entities/repositories; implement after approval.

**Stage 4 — Security (conditional)**
Check the Stage 1 design note: does this feature add a protected endpoint, touch authentication, or introduce a new role/permission? If yes, read `05-security.md`, propose the config/`@PreAuthorize` rules, and implement after approval. If no, say the stage is being skipped and why, then do the proceed check.

**Stage 5 — Testing**
Read `06-testing.md`. Propose the unit tests (service/mapper) and integration tests (controller/repository), including an authorized/unauthorized pair if Stage 4 ran; implement after approval.

**Stage 6 — Code Review**
Read `07-code-reviewer.md`. The review only reports findings, so no pre-approval is needed to run it: review everything from Stages 2–5 against the spec, standards, edge cases, failure handling, and production-readiness checklist, then present the report and do the proceed check. If the verdict is `Changes required`, each fix follows the propose → approve → implement steps via its owning agent, then re-review the changed files before moving on.

**Stage 7 — Observability (optional)**
Read `12-observability.md`. Run when the feature adds operations, external calls, or failure modes worth logging or measuring, or when the project has no logging/health/metrics setup yet; otherwise skip and say why. Propose, implement after approval, then have the changed files re-reviewed by `07-code-reviewer.md`.

**Stage 8 — DevOps / CI-CD (optional)**
Read `08-devops.md`. Run when the feature adds config values, environment variables, or infrastructure needs, or when the project has no Dockerfile/CI yet; otherwise skip and say why. Propose, implement after approval, then re-review the changed files.

**Stage 9 — Documentation (optional)**
Read `11-documentation.md`. Run at the end of a feature to update the README, API usage docs, runbook, `schema.md`, and spec status; skip only if nothing user-facing or operational changed. Propose, implement after approval.

**Stage 10 — Wrap-up**
Summarize every file created/changed across all stages. Flag anything that forced a deviation from `ai/standards/` or `ai/skills/` so those docs can be updated deliberately rather than drifting silently.

## Bug-fix flow (separate from the feature pipeline)

When the user reports a defect (failing test, error, wrong behavior) instead of a new feature, don't run the stages above. Read `10-bug-fixer.md` and follow its steps with the same two checkpoints: propose the reproduction and root-cause analysis plus the minimal fix and wait for approval, implement (regression test first, then fix) and report, then ask whether to proceed to review by `07-code-reviewer.md`. If the "bug" turns out to be missing behavior, switch to the feature pipeline starting at Stage 0.

## Rules

- Never skip Stage 1, even for features that feel small — it's what scopes the rest.
- Two approvals per stage: one before implementation (the plan), one after (permission to proceed to the next stage). "Looks good", "yes", "continue", or a requested change all count as a response — silence doesn't.
- If the user requests changes to a proposal, revise it and re-ask before implementing.
- If the user says "run the rest without stopping," honor that but still show each stage's plan and results as they land, in order.
- If a later stage exposes a problem in an earlier stage's output (e.g. testing reveals a missing service method), loop back to the agent that owns that concern, propose the fix, get approval, implement, and re-confirm before resuming forward progress — don't patch it out-of-band from inside a later stage.
- Every stage's output must comply with `ai/standards/*.md`. If a requirement can't be met without deviating from a standard, say so explicitly in the proposal instead of silently working around it.
