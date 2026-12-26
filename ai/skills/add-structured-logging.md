# Skill: Add Structured Logging and Correlation IDs

Used by: `ai/agents/12-observability.md`

## Steps

1. Enable Spring Boot's built-in structured logging for non-local profiles in `application-prod.yml`: `logging.structured.format.console: ecs` (or `logstash`). Keep the default readable format in `application-dev.yml`.
2. Add a `OncePerRequestFilter` (under `config/` or `observability/`, run early) that reads `X-Request-Id` from the request or generates a UUID, puts it in the SLF4J `MDC` under `requestId`, sets it as a response header, and clears the MDC in a `finally` block.
3. Include `requestId` in `ProblemDetail` error responses from the global exception handler (as a property).
4. Use SLF4J parameterized messages only. Levels: `INFO` for business events (service layer), `WARN` for expected failures (validation, not found, conflicts), `ERROR` for unexpected failures, logged once in the global handler.
5. Never log secrets, tokens, passwords, full request/response bodies, or PII.
6. For async code, propagate the MDC (task decorator) so the ID isn't lost.

## Example shape

```java
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-Request-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String id = Optional.ofNullable(request.getHeader(HEADER)).orElseGet(() -> UUID.randomUUID().toString());
        MDC.put("requestId", id);
        response.setHeader(HEADER, id);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("requestId");
        }
    }
}
```
