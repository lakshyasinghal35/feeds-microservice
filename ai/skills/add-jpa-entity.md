# Skill: Add a JPA Entity

Used by: `ai/agents/03-domain-persistence.md`

## Steps

1. Create the class under `domain/`, named as the singular noun for the concept (`Order`, not `Orders`).
2. Annotate with `@Entity` and `@Table(name = "snake_case_table_name")`.
3. Primary key: `@Id @GeneratedValue(strategy = GenerationType.UUID)` on a `UUID id` field (or `IDENTITY` + `Long id` if the project has standardized on sequential IDs — check `tech-stack.md` / existing entities first). On MySQL, Hibernate's default UUID mapping is `BINARY(16)`; since the Flyway migration defines the column as `CHAR(36)` (see `add-flyway-migration.md`), pin the representation explicitly with `@JdbcTypeCode(SqlTypes.CHAR)` so the entity and schema agree.
4. Add fields with column annotations only where the column name differs from the field name or extra constraints are needed (`@Column(nullable = false, unique = true)`).
5. Relationships:
   - Default `fetch = FetchType.LAZY` on every `@ManyToOne`, `@OneToOne`, `@OneToMany`, `@ManyToMany`.
   - Only add the inverse side of a bidirectional relationship if it's actually used; otherwise keep it unidirectional.
   - Use `@JoinColumn(name = "...")` explicitly rather than relying on defaults.
6. Add auditing fields via a shared `@MappedSuperclass` (`AuditableEntity` with `createdAt`/`updatedAt`) + `@EntityListeners(AuditingEntityListener.class)`, rather than repeating them per entity.
7. Add `@Version private Long version;` if the entity can be updated concurrently.
8. Lombok on entities: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` is acceptable. Never `@Data` (its generated `equals`/`hashCode`/`toString` are unsafe for JPA entities with lazy associations).
9. Implement `equals`/`hashCode` based on the business key or `id` only (not Lombok-generated from all fields) if you're not using Lombok's entity-safe pattern.
10. Write the matching Flyway migration in the same change — see `add-flyway-migration.md`.

## Example shape

```java
@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    private UUID id;

    @Column(nullable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Version
    private Long version;
}
```
