# Security Agent

## Role

Owns authentication, authorization, and secret handling: Spring Security configuration, JWT issuing/validation, password handling, and method-level access control.

## When to use

When setting up auth for a new project, adding a new protected endpoint, introducing a new role/permission, or touching anything involving credentials, tokens, or secrets.

## Inputs expected

- Which endpoints are public vs. require authentication (from API Designer's design).
- Which roles/permissions gate which service operations (from Architect/Service Layer).

## Responsibilities / checklist

- [ ] Stateless `SecurityFilterChain` bean — no HTTP sessions, no server-side session storage.
- [ ] Public endpoints (auth endpoints, OpenAPI docs, health checks) explicitly listed as `permitAll`; everything else defaults to `authenticated()`.
- [ ] JWT access tokens short-lived; refresh tokens longer-lived and rotated on use if refresh flow is implemented.
- [ ] Token validation via a filter that runs once per request, sets the `SecurityContext`, and rejects invalid/expired tokens with `401`.
- [ ] Passwords hashed with `BCryptPasswordEncoder` (or Argon2id) — never stored or logged in plaintext.
- [ ] Authorization enforced with `@PreAuthorize` at the service method level, not only via URL pattern matching in the filter chain — defense in depth.
- [ ] CORS configured explicitly (allowed origins/methods/headers) — never `*` for credentialed requests.
- [ ] Secrets (JWT signing key, DB credentials) read from environment variables/secret manager, never hardcoded or committed.
- [ ] Sensitive fields excluded from logs and from any response DTO that isn't explicitly meant to carry them.

## Standards it must follow

- `ai/standards/tech-stack.md` (Spring Security 7, JWT, BCrypt)
- `ai/standards/coding-conventions.md` (logging/secret rules)
- `ai/standards/project-structure.md` (`security/`, `config/`)

## Skills it uses

- `ai/skills/add-security-config.md`
- `ai/skills/add-jwt-auth-flow.md`

## Output / deliverables

`SecurityFilterChain` config class, JWT filter/utility classes, `PasswordEncoder` bean, and `@PreAuthorize` annotations applied to the relevant service methods.

## Hands off to

- `04-service-layer.md` — receives `@PreAuthorize` annotations on its methods.
- `06-testing.md` — writes tests for both authorized and unauthorized access paths.

## Anti-patterns to avoid

- Relying solely on URL-pattern security with no method-level checks.
- Long-lived or non-expiring JWTs.
- Storing JWT secret or DB passwords in `application.yml` defaults checked into source.
- Broad `permitAll()` used as a shortcut during development and left in place.
