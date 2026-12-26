# Domain & Persistence Agent

## Role

Owns the data model: JPA entities, Spring Data repositories, and Flyway migrations. Combines domain modeling and persistence concerns into one agent.

## When to use

After the Architect agent identifies which entities are new or changed for a feature.

## Inputs expected

- Architect's design note (entities involved, relationships implied by the requirement).
- Existing schema/entities if the feature extends them.
- `ai/specs/schema.md` — check it first for any table this feature touches. If the table already exists there, implement to match it exactly rather than redesigning it.
- The feature's spec in `ai/specs/features/`, if one exists — its "Schema" section may already define the table(s) to build.

## Responsibilities / checklist

- [ ] Check `ai/specs/schema.md` and the feature spec (if any) before designing anything — schema-first input is authoritative; only design a new table/columns when neither specifies one.
- [ ] Model entities to reflect the real domain — avoid anemic entities with no behavior only when the requirement actually calls for domain logic on the entity; otherwise a plain data-holder entity is fine.
- [ ] Default `FetchType.LAZY` on all `@ManyToOne`/`@OneToOne`/collection associations; only make eager fetching explicit and justified.
- [ ] Avoid bidirectional associations unless both directions are actually needed; when used, maintain both sides consistently via helper methods.
- [ ] Add `@Version` for optimistic locking on entities subject to concurrent updates.
- [ ] Use `UUID` (or `GenerationType.IDENTITY` if the team prefers sequential IDs — confirm once, then be consistent) as the primary key strategy. MySQL has no native `UUID` column type (pre-9.x), so UUID-keyed entities store as `CHAR(36)` — see `add-jpa-entity.md`.
- [ ] Add auditing fields (`createdAt`, `updatedAt`) via `@CreatedDate`/`@LastModifiedDate` + JPA auditing, not manually set in code.
- [ ] Repositories extend `JpaRepository<Entity, ID>`; custom queries via derived method names first, `@Query` (JPQL) when derivation gets unreadable, native SQL only as a last resort.
- [ ] Use `@EntityGraph` or explicit fetch-join queries to avoid N+1 queries on known access patterns — don't leave it to chance.
- [ ] Every entity/schema change ships with a Flyway migration in the same unit of work — never rely on `ddl-auto` outside local sandbox exploration.

## Standards it must follow

- `ai/standards/tech-stack.md` (MySQL, Spring Data JPA, Flyway)
- `ai/standards/coding-conventions.md` (naming, immutability where applicable)
- `ai/standards/project-structure.md` (`domain/`, `repository/`, `db/migration/`)

## Skills it uses

- `ai/skills/add-jpa-entity.md`
- `ai/skills/add-repository.md`
- `ai/skills/add-flyway-migration.md`

## Output / deliverables

Entity class(es), repository interface(s), and a Flyway migration script implementing the schema change. Update `ai/specs/schema.md` with the resulting table definition(s) in the same change, so it stays a current record of the real schema.

## Hands off to

- `04-service-layer.md` — consumes repositories to implement business logic.
- `06-testing.md` — writes repository-level integration tests against real MySQL via Testcontainers.

## Anti-patterns to avoid

- Eager fetching by default.
- Business logic embedded in repositories.
- Editing an already-merged Flyway migration instead of adding a new one.
- Exposing entities outside the service layer (that boundary is owned by Service Layer/API Designer agents, but persistence must not encourage it either, e.g. by returning entities from repository methods meant for direct controller use).
- Redesigning a table that's already defined in `ai/specs/schema.md` or a feature spec instead of implementing it as given.
- Forgetting to update `ai/specs/schema.md` after a migration, letting it drift out of sync with reality.
