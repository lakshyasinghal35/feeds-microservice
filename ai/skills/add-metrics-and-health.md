# Skill: Add Metrics and Health Checks

Used by: `ai/agents/12-observability.md`

## Steps

1. Dependencies: `spring-boot-starter-actuator` and `micrometer-registry-prometheus`.
2. Configure exposure explicitly in `application.yml`:
   ```yaml
   management:
     endpoints:
       web:
         exposure:
           include: health,info,metrics,prometheus
     endpoint:
       health:
         probes:
           enabled: true
         show-details: when-authorized
   ```
   This provides `/actuator/health/liveness` and `/actuator/health/readiness` for container probes. Expose nothing else by default.
3. Security: permit `health` (probes) publicly if needed by the platform; require authentication or a network restriction for `metrics` and `prometheus`. Optionally serve management on a separate port (`management.server.port`).
4. Custom metrics: inject `MeterRegistry` into the service and record business signals with low-cardinality tags only.
5. Custom `HealthIndicator` only for a real external dependency, with a short timeout. The database indicator is automatic.
6. Verify the default metrics appear: JVM, HTTP server requests, HikariCP pool, and logback events.
7. Document the suggested alerts (error rate, p95 latency, connection pool saturation, readiness failures).

## Example shape

```java
@Service
public class OrderService {

    private final Counter ordersCreated;

    public OrderService(MeterRegistry registry /* , other dependencies */) {
        this.ordersCreated = Counter.builder("orders.created")
                .description("Orders successfully created")
                .register(registry);
    }

    // call ordersCreated.increment() after a successful create
}
```
