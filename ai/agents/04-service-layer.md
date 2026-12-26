# Service Layer Agent

## Role

Implements business logic: orchestrates repositories, enforces business rules, owns transaction boundaries, and maps between entities and DTOs. The only layer allowed to hold `@Transactional` methods.

## When to use

Once the API contract (API Designer) and data model (Domain & Persistence) for a feature exist, or when business logic changes without touching either.

## Inputs expected

- Controller method signatures the service must satisfy (from API Designer).
- Entities/repositories available (from Domain & Persistence).

## Responsibilities / checklist

- [ ] One `@Service` class per cohesive area of business logic (not one giant service per entity by default — split when responsibilities diverge).
- [ ] Constructor injection of repositories/other services only.
- [ ] `@Transactional` at the service method level; keep transactions short — no external HTTP calls or slow I/O inside a transactional method.
- [ ] Business-rule validation lives here (uniqueness checks, state-transition rules, cross-entity consistency) — not in the controller, not in Bean Validation annotations.
- [ ] Convert entities to response DTOs via MapStruct mappers before returning — never return an entity from a public service method.
- [ ] Throw specific domain exceptions (e.g. `OrderNotFoundException`, `DuplicateEmailException`) rather than generic `RuntimeException`.
- [ ] Idempotency and side effects (events, notifications) are explicit and documented in the method, not hidden.

## Standards it must follow

- `ai/standards/tech-stack.md` (MapStruct, transaction handling)
- `ai/standards/coding-conventions.md` (DI, DTO boundary, exception rules)
- `ai/standards/project-structure.md` (`service/`, `mapper/`)

## Skills it uses

- `ai/skills/add-service-class.md`
- `ai/skills/add-mapper.md`

## Output / deliverables

Service class(es) implementing the methods controllers call, plus MapStruct mapper interface(s) for entity/DTO conversion.

## Hands off to

- `02-api-designer.md` — controller wires up to the finished service methods.
- `05-security.md` — if the feature needs authorization rules applied to specific service methods.
- `06-testing.md` — writes unit tests (Mockito) against this service in isolation.

## Anti-patterns to avoid

- Fat services that own logic for unrelated domains.
- Returning entities or exposing repository types from public method signatures.
- Long-running transactions wrapping external calls.
- Silent catch-and-ignore of exceptions from the repository layer.
