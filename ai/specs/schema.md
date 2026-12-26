# Database Schema

Living record of the actual MySQL schema, kept in sync with the Flyway migrations under `src/main/resources/db/migration/`. Flyway migrations are the executable source of truth; this file is the human/agent-readable summary of what they produce — update it whenever a migration changes the schema.

Read `ai/standards/tech-stack.md` and `ai/skills/add-flyway-migration.md` for the conventions (`CHAR(36)` UUID keys, `InnoDB`, `utf8mb4`, etc.) that every table below should follow.

Add one section per table as it's created. Template for a new entry:

```markdown
## {table_name}

Introduced in: `V{n}__{description}.sql`

| Column | Type | Constraints | Notes |
|---|---|---|---|
| id | CHAR(36) | PRIMARY KEY | |
| ... | ... | ... | |

Relationships:
- `{column}` -> `{other_table}.{column}` (FOREIGN KEY, ON DELETE ...)

Indexes:
- `idx_{table}_{column}` on `{column}`
```

---

_No tables yet — this section fills in as the schema is built out._
