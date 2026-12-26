# AI Agent Framework — Java Spring Backend

This folder defines the AI agents used to design and build this project's backend, per the project workflow: agents are defined first, then used for actual development.

## Layout

```
ai/
├── standards/    # locked technical/coding rules every agent must follow
├── agents/       # agent persona docs — role, checklist, inputs/outputs
├── skills/       # plain how-to reference docs each agent points to for concrete steps
└── specs/        # your custom feature specs and the living DB schema doc
```

## Standards

Read these once, they apply to everything:

- `standards/tech-stack.md` — locked libraries/tools (Java 21, Spring Boot 4.1, Maven, MySQL, Flyway, springdoc-openapi, Spring Security + JWT, JUnit 5/Mockito/Testcontainers).
- `standards/coding-conventions.md` — naming, layering, DI, DTO/entity boundary, exceptions, logging.
- `standards/project-structure.md` — target Maven directory tree and package layout.

## Agents

Use in this order for a typical feature; steps 2 and 3 can run in parallel:

0. `agents/00-orchestrator.md` — optional. Runs the feature stages (optional Stage 0 requirements, stages 1–10) below automatically within one conversation, proposing each stage's plan for approval before implementing, then asking whether to proceed to the next stage, instead of you invoking each agent yourself. Say "use the orchestrator to build <feature>" to trigger it.
1. `agents/01-architect.md` — scopes the feature: entities, endpoints, cross-cutting concerns. Produces a design note, not code.
2. `agents/02-api-designer.md` — REST endpoints, DTOs, OpenAPI docs.
3. `agents/03-domain-persistence.md` — JPA entities, repositories, Flyway migrations.
4. `agents/04-service-layer.md` — business logic, transactions, entity/DTO mapping. Consumes output of 2 and 3.
5. `agents/05-security.md` — auth config and access rules, whenever the feature touches protected endpoints or new roles.
6. `agents/06-testing.md` — unit + integration tests.
7. `agents/07-code-reviewer.md` — final independent review: standards compliance, edge cases, error handling, security, performance, production readiness. Reports findings and routes fixes back to the owning agent.

Optional/specialist agents (run before or after the core pipeline, or on their own):

- `agents/09-requirements-writer.md` — before the Architect: turns a rough idea into an approved spec in `specs/features/`.
- `agents/12-observability.md` — structured logging, correlation IDs, health checks, metrics.
- `agents/08-devops.md` — Dockerfile, local compose, GitHub Actions CI, per-environment config.
- `agents/11-documentation.md` — README, API usage docs, runbook, schema/spec sync.
- `agents/10-bug-fixer.md` — separate flow for defects: reproduce, regression test, root cause, minimal fix. Not part of the feature pipeline.

Each agent file states its role, when to invoke it, what it expects as input, a responsibility checklist, which standards/skills it must use, what it hands off, and its anti-patterns.

## Skills

`skills/` holds one how-to doc per concrete task (e.g. `add-jpa-entity.md`, `add-rest-endpoint.md`, `add-jwt-auth-flow.md`). Agent docs reference the specific skills relevant to their role — use those for the mechanical "how", and the agent doc for the "what/why/checklist".

## Specs

`specs/` is where you hand agents decisions you've already made, instead of leaving them to the agent's judgment:

- `specs/features/{feature}.md` — a custom spec for one feature (requirements, constraints, schema, API contract, security notes). Copy `specs/features/_TEMPLATE.md` to start one.
- `specs/schema.md` — a living, human-readable record of the actual DB schema, kept in sync with Flyway migrations. Write into it up front for a schema-first feature, or let the persistence agent append to it after designing a table itself.

Any agent that finds a relevant spec or schema entry treats it as authoritative and implements to match, rather than redesigning it — see `specs/README.md`.

## How to use this for a new feature

**Manual, one agent at a time:**

1. Describe the feature/requirement (optionally: write a spec in `specs/features/` first).
2. Apply `01-architect.md` to scope it.
3. Apply `02-api-designer.md` and `03-domain-persistence.md`.
4. Apply `04-service-layer.md` to wire business logic between them.
5. Apply `05-security.md` if the feature is protected or introduces new roles.
6. Apply `06-testing.md` to verify everything built in steps 2–5.
7. Apply `07-code-reviewer.md` for the final review; fix findings via the owning agents.

**Automated:** describe the feature (or point at a spec) and say "use the orchestrator" — `agents/00-orchestrator.md` runs the same stages in order (with optional stages skipped when not needed), proposing each stage for your approval before implementing, then checking it's okay to move to the next.

If a step reveals a gap in `standards/` or `skills/`, update those files rather than making an undocumented one-off exception.
