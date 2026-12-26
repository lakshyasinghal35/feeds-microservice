# Specs

A standing place to hand agents specifications you've already decided, so they implement to match instead of designing from scratch. Anything in here is treated as authoritative input, on top of (not instead of) the rules in `ai/standards/`.

```
ai/specs/
├── README.md          # this file
├── schema.md           # living project-wide DB schema — source of truth for the persistence agent
└── features/
    ├── _TEMPLATE.md    # copy this for a new feature spec
    └── {feature}.md    # one file per feature you've written a custom spec for
```

## Feature specs (`features/`)

Use these when you have specific requirements, constraints, or contract decisions for a feature that shouldn't be left to an agent's judgment — e.g. "one review per user per product," "soft-delete, not hard-delete," "responses must be cursor-paginated."

1. Copy `features/_TEMPLATE.md` to `features/{feature-name}.md`.
2. Fill in what you already know; leave the rest blank — agents fill gaps using `ai/standards/` and their own judgment.
3. Reference it when kicking off a feature: "Use the orchestrator to build the feature described in `ai/specs/features/product-reviews.md`."
4. Every agent in the pipeline treats a linked spec as authoritative. If something in it conflicts with `ai/standards/`, the agent should flag the conflict rather than silently picking one side.

## Schema (`schema.md`)

A living, human-readable summary of the actual database schema — table by table, kept in sync with Flyway migrations as they're written. This is documentation, not the executable source of truth (the Flyway migrations in `src/main/resources/db/migration/` are); `schema.md` should always match what those migrations produce.

Two ways to use it:

- **Schema-first:** write the table(s) you want into `schema.md` yourself before building a feature. The domain-persistence agent (`ai/agents/03-domain-persistence.md`) implements entities/migrations to match exactly, rather than designing the schema itself.
- **Schema-as-record:** if you let the agent design the schema, it appends the resulting table definition(s) to `schema.md` once the migration is written, so the file always reflects current reality and the next feature that touches the same tables has something to read.

Start the file empty (just the header) for a brand-new project; add a section per table as tables are created.
