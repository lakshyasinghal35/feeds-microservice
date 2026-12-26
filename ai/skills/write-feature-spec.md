# Skill: Write a Feature Spec

Used by: `ai/agents/09-requirements-writer.md`

## Steps

1. Read `ai/specs/features/_TEMPLATE.md`, `ai/specs/schema.md`, and any existing specs the feature relates to.
2. Copy the template to `ai/specs/features/{kebab-case-name}.md`.
3. Draft each section from the user's description. Prefix inferred items with "Assumption:".
4. Ask the user questions in small batches (3-5), prioritizing rules that change behavior: uniqueness, who can do what, what happens on failure, deletion semantics, limits and sizes, pagination, ordering.
5. Run the edge-case probe: duplicates, empty and maximum inputs, invalid state transitions, concurrent requests, partial failure, deleted/related entities.
6. Write acceptance criteria as testable Given/When/Then or plain statements, each with a concrete expected status code or outcome.
7. Fill "Schema" by referencing existing tables and listing only new columns/tables; fill "Out of scope".
8. List remaining open questions at the bottom; resolve them before approval.
9. Present the spec to the user; set `Status: approved` only after they confirm.

## Good vs vague criteria

- Good: "A second review by the same user on the same product returns 409 with error code `REVIEW_ALREADY_EXISTS`."
- Vague: "Duplicate reviews should be handled."
