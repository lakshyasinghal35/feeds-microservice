# Tech Stack Standard

Locked stack for all backend work in this project. Agents must not introduce alternative libraries/tools without updating this file first.

## Core

| Concern | Choice | Notes |
|---|---|---|
| Language | Java 21 (LTS) | Use records, sealed interfaces, pattern matching, virtual threads where they simplify code. |
| Framework | Spring Boot 4.1.x | Built on Spring Framework 7. |
| Build tool | Maven | Single `pom.xml` per module. Wrapper (`mvnw`) committed to repo. |
| Packaging | Executable jar, containerized with Docker | Multi-stage `Dockerfile` (build stage + slim JRE runtime stage). |

## Persistence

| Concern | Choice | Notes |
|---|---|---|
| Database | MySQL 8.4 (LTS) | Local dev via Docker Compose / Testcontainers. |
| ORM | Spring Data JPA + Hibernate | See `add-jpa-entity.md`, `add-repository.md`. |
| Migrations | Flyway (with `flyway-mysql` dependency added alongside `flyway-core`) | SQL migrations only, no `ddl-auto: update` outside local sandboxing. See `add-flyway-migration.md`. |
| Connection pool | HikariCP (Spring Boot default) | Tune `maximum-pool-size` per environment. |

## API

| Concern | Choice | Notes |
|---|---|---|
| Style | REST over HTTP, JSON | URI-versioned: `/api/v1/...`. |
| Docs | springdoc-openapi (OpenAPI 3) | Auto-generated from controller/DTO annotations. |
| DTOs | Java records | Never expose JPA entities directly. |
| Validation | Jakarta Bean Validation | Annotate request DTOs, validate at controller boundary with `@Valid`. |
| Mapping | MapStruct | Entity <-> DTO mapping, compile-time generated. |
| Error format | RFC 7807 `ProblemDetail` | Centralized via `@RestControllerAdvice`. |

## Security

| Concern | Choice | Notes |
|---|---|---|
| Framework | Spring Security 7 | Stateless, no server-side sessions. |
| AuthN | JWT (access + refresh token) | See `add-jwt-auth-flow.md`. |
| Password hashing | BCrypt (or Argon2id if available) | Via `PasswordEncoder` bean. |
| AuthZ | Method security (`@PreAuthorize`) + role/permission model | Roles defined per domain, not hardcoded per endpoint. |
| Secrets | Environment variables / secret manager | Never committed to source or `application.yml` defaults. |

## Testing

| Concern | Choice | Notes |
|---|---|---|
| Unit tests | JUnit 5 + Mockito | No Spring context; test business logic in isolation. |
| Assertions | AssertJ | Fluent assertions over plain JUnit asserts. |
| Integration tests | `@SpringBootTest` + Testcontainers (MySQL) | Real database, real Spring context, no H2/in-memory substitutes. |
| API tests | MockMvc or `WebTestClient` | Exercise controllers through the HTTP layer. |

## Delivery & Operations

| Concern | Choice | Notes |
|---|---|---|
| CI | GitHub Actions | `.github/workflows/ci.yml`: `./mvnw verify` with Testcontainers; see `add-ci-pipeline.md`. |
| Containers | Docker, Docker Compose for local dev | See `add-dockerfile.md`. |
| Logging | SLF4J + Spring Boot structured logging (JSON) | Correlation ID via MDC; see `add-structured-logging.md`. |
| Health & metrics | Spring Boot Actuator + Micrometer (Prometheus endpoint) | Liveness/readiness probes; see `add-metrics-and-health.md`. |
| Tracing | Not included yet | Add (e.g. OpenTelemetry) only by updating this file first. |
| Docs | README + `docs/` (API guide, runbook) + OpenAPI | See `write-project-docs.md`. |

## Lombok

Optional, minimal use only: `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder` on JPA entities where boilerplate would otherwise be heavy. Never use `@Data` on entities (breaks `equals`/`hashCode`/lazy-loading safety). DTOs use records instead of Lombok.

## Versions

Pin exact versions in `pom.xml` via Spring Boot's dependency-management BOM. Do not hand-pin transitive versions unless resolving a conflict. Review/bump the Boot BOM version deliberately, not automatically.
