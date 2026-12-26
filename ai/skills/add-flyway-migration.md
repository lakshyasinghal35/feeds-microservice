# Skill: Add a Flyway Migration

Used by: `ai/agents/03-domain-persistence.md`

## Steps

1. File location: `src/main/resources/db/migration/`.
2. Naming: `V{n}__{short_description}.sql` — strictly incrementing integer, double underscore, snake_case description (`V7__add_orders_table.sql`).
3. Find the current highest `V{n}` already in the folder; the new file is `n+1`. Never reuse or skip numbers.
4. One logical schema change per migration (one new table, or one alteration) — don't bundle unrelated changes.
5. Write plain SQL, not JPA/Hibernate DDL export — this is the source of truth for the schema, independent of entity mapping.
6. Include constraints explicitly (`NOT NULL`, `UNIQUE`, `FOREIGN KEY ... ON DELETE ...`) — don't rely on the entity annotations to enforce them at the DB level.
7. For destructive changes (drop column, drop table), confirm nothing still reads/writes it, and consider a two-step migration (deprecate, then remove in a later release) for anything already deployed.
8. Never edit a migration file that has already been merged/deployed — add a new migration to correct it instead. Flyway checksums will reject a modified historical migration.
9. Add a short comment header in the file stating what it does and why, if not obvious from the filename.

## Example

`V7__add_orders_table.sql`:

```sql
CREATE TABLE orders (
    id              CHAR(36)     PRIMARY KEY,
    customer_email  VARCHAR(255) NOT NULL,
    status          VARCHAR(50)  NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version         BIGINT       NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_orders_customer_email ON orders (customer_email);
```

MySQL notes: UUID primary keys store as `CHAR(36)` (no native `UUID` column type pre-9.x). Always specify `ENGINE=InnoDB` (required for foreign keys/transactions) and `DEFAULT CHARSET=utf8mb4` explicitly rather than relying on server defaults.
