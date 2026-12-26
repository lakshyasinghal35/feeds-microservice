# Project Structure Standard

Target directory layout for any Spring Boot backend generated in this project. Package-by-layer, single Maven module, unless a future architect decision (recorded in `ai/agents/01-architect.md` output) says otherwise.

Base package placeholder: `com.company.app` — replace `company`/`app` with the real org/app name once known, and keep it consistent everywhere below.

```
project-root/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/
├── Dockerfile
├── docker-compose.yml                  # local MySQL for dev
├── ai/                                 # this folder
├── src/
│   ├── main/
│   │   ├── java/com/company/app/
│   │   │   ├── Application.java        # @SpringBootApplication main class
│   │   │   ├── config/                 # SecurityConfig, OpenApiConfig, WebConfig, JpaAuditingConfig...
│   │   │   ├── controller/             # @RestController classes, one per resource
│   │   │   ├── dto/
│   │   │   │   ├── request/            # incoming request records
│   │   │   │   └── response/           # outgoing response records
│   │   │   ├── service/                # @Service classes (business logic)
│   │   │   ├── domain/                 # @Entity classes (JPA)
│   │   │   ├── repository/             # Spring Data JPA interfaces
│   │   │   ├── mapper/                 # MapStruct mapper interfaces
│   │   │   ├── security/               # JWT filter, UserDetailsService, security-specific beans
│   │   │   ├── exception/              # custom exceptions + @RestControllerAdvice handler
│   │   │   └── validation/             # custom Bean Validation constraints (optional)
│   │   └── resources/
│   │       ├── application.yml         # common config
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/           # Flyway scripts: V1__init.sql, V2__add_orders.sql, ...
│   └── test/
│       ├── java/com/company/app/
│       │   ├── unit/                   # mirrors main packages; Mockito-based, no Spring context
│       │   │   ├── service/
│       │   │   └── mapper/
│       │   └── integration/            # @SpringBootTest + Testcontainers
│       │       ├── controller/
│       │       └── repository/
│       └── resources/
│           └── application-test.yml
```

## Rules

- One package per concern (`controller`, `service`, `repository`, `domain`, `dto`, `mapper`, `security`, `exception`, `config`). Do not mix concerns inside a package.
- Sub-package by feature only inside `controller`/`service`/`domain` if the app grows large enough that a flat package becomes unwieldy (e.g. `service.order`, `service.payment`) — introduce this split deliberately, not by default.
- Test package mirrors the main package it covers, under `unit/` or `integration/` depending on test type — never mixed in the same directory as the class under test.
- Flyway migration files are named `V{n}__{short_description}.sql`, strictly incrementing, never edited after being merged (see `ai/skills/add-flyway-migration.md`).
- Every new feature typically touches: `domain/` + `repository/` + `db/migration/` (persistence agent) → `dto/` + `mapper/` (api-designer/service-layer agents) → `service/` (service-layer agent) → `controller/` (api-designer agent) → `unit/` + `integration/` tests (testing agent).
