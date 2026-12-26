# Skill: Add an Integration Test

Used by: `ai/agents/06-testing.md`

## Steps

1. Location: `test/java/.../integration/{layer}/`, mirroring the package of the class under test.
2. Annotate the class `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` for controller tests, or plain `@SpringBootTest` + `@DataJpaTest`-style scope for repository-only tests.
3. Extend/compose the shared Testcontainers base class (see `add-testcontainer-setup.md`) rather than configuring a container per test class.
4. For controller tests, autowire `MockMvc` (or `WebTestClient` for reactive/full-stack HTTP calls) and drive requests through the real HTTP layer, asserting status code and response body shape.
5. For repository tests, autowire the real repository, persist test data via it (or a test data builder), and assert on query results — this is where N+1/fetch-graph behavior actually gets verified.
6. Reset relevant data between tests (`@Transactional` + rollback on the test, or explicit cleanup) so tests don't leak state into each other.
7. Cover authorization: at least one test hitting a protected endpoint without a valid token expecting `401`/`403`.
8. Don't mock the database or security filter chain in what's meant to be an integration test — that defeats the purpose; use unit tests for that.

## Example shape

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderControllerIT extends MySqlTestcontainerBase {

    @Autowired MockMvcTester mvc;

    @Test
    void createOrder_returns201_withValidRequest() {
        mvc.post().uri("/api/v1/orders")
           .contentType(MediaType.APPLICATION_JSON)
           .content("""
               {"customerEmail":"a@example.com","items":[{"sku":"X1","qty":1}]}
               """)
           .exchange()
           .assertThat().hasStatus(HttpStatus.CREATED);
    }
}
```
