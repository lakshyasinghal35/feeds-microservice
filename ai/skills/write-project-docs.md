# Skill: Write Project Documentation

Used by: `ai/agents/11-documentation.md`

## Steps

1. **README.md** (project root): one-paragraph purpose; prerequisites; quick start (`docker compose up -d`, `./mvnw spring-boot:run`); how to run tests (`./mvnw verify`); environment variables table (name, purpose, example placeholder); links to the OpenAPI UI and `ai/`.
2. **Verify every command** by running it or confirming it against the build files before writing it down.
3. **API usage guide** (`docs/api.md`): for each endpoint group, a short description and a sample request/response (`curl`), including how to obtain and send the JWT, and the error format (`ProblemDetail`).
4. **OpenAPI check:** open the generated spec; confirm every endpoint has a summary, request/response schemas, and all error status codes.
5. **Schema sync:** compare `ai/specs/schema.md` with the Flyway migrations and entity mappings; fix any drift.
6. **Spec status:** set the feature spec to `Status: built`; note deviations.
7. **Runbook** (`docs/runbook.md`): start, stop, deploy, roll back (including the migration forward-fix approach), health and metrics endpoints, and a table of common symptoms, likely causes, and fixes.
8. **Changelog** (`CHANGELOG.md`): add an entry per release or feature; mark breaking API changes clearly.
9. Scan all docs for secrets, real hostnames, and credentials; remove them.
