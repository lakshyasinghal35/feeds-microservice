# Skill: Add Testcontainers Setup

Used by: `ai/agents/06-testing.md`

## Steps

1. Add `org.testcontainers:mysql` and `org.testcontainers:junit-jupiter` as `test` scope dependencies.
2. Create one shared base class (e.g. `MySqlTestcontainerBase`) that all integration tests extend — don't declare a new container per test class.
3. Use a single static container instance reused across the whole test run (container starts once, not per test class) to keep the suite fast.
4. Wire the container's JDBC URL/credentials into Spring via `@DynamicPropertySource`, overriding `spring.datasource.*`.
5. Let Flyway run its normal migrations against the container on context startup — this is what makes integration tests a true schema-compatibility check, not just app-logic verification. Make sure `flyway-mysql` is on the classpath (see `tech-stack.md`).
6. Do not use H2 or any in-memory substitute for integration tests — the whole point is testing against the real database engine (MySQL-specific SQL, constraints, types, collation).

## Example shape

```java
@Testcontainers
public abstract class MySqlTestcontainerBase {

    @Container
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>("mysql:8.4")
                    .withDatabaseName("test_db")
                    .withReuse(true);

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
    }
}
```
