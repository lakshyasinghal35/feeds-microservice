# Skill: Add a Spring Data Repository

Used by: `ai/agents/03-domain-persistence.md`

## Steps

1. Create an interface under `repository/`, named `{Entity}Repository`.
2. Extend `JpaRepository<Entity, IdType>` (add `JpaSpecificationExecutor<Entity>` only if dynamic/optional-filter queries are actually needed).
3. Prefer derived query methods first: `findByCustomerEmail`, `existsByEmail`, `findByStatusAndCreatedAtAfter(...)`.
4. When a derived name would get long/unreadable, switch to `@Query("...")` with JPQL, named parameters (`:paramName`), not positional (`?1`).
5. For known access patterns that would otherwise cause N+1 queries, add an explicit fetch:
   ```java
   @EntityGraph(attributePaths = {"items"})
   Optional<Order> findWithItemsById(UUID id);
   ```
   or a JPQL fetch join.
6. For list endpoints, return `Page<Entity>` from a method accepting `Pageable` rather than loading a full `List<Entity>`.
7. Native SQL (`@Query(nativeQuery = true)`) only when JPQL genuinely cannot express the query (e.g. DB-specific functions) — document why in a comment.
8. Do not put business logic in the repository — it returns data, nothing else.

## Example shape

```java
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"items"})
    Optional<Order> findWithItemsById(UUID id);

    boolean existsByCustomerEmailAndStatus(String email, OrderStatus status);
}
```
