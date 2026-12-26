# Feature: {name}

Status: draft | approved | built

## Summary

One or two sentences on what this feature does and why.

## Functional requirements

- What must the feature do, specifically? Include rules an agent shouldn't have to guess (e.g. "one review per user per product", "cancelling an order after shipment is not allowed").

## Non-functional constraints

- Performance, pagination style, rate limits, idempotency requirements, etc. Leave blank to defer to `ai/standards/`.

## Schema

- Reference existing tables in `ai/specs/schema.md` this touches, and/or describe new tables/columns here. Leave blank to let the domain-persistence agent design it (and append the result to `schema.md`).

## API contract notes

- Specific endpoint shapes, status codes, or response fields you already know you want. Leave blank to let the api-designer agent decide per `ai/standards/`.

## Security notes

- Who can do this action? New roles/permissions needed? Leave blank if the feature is unauthenticated or uses existing roles.

## Out of scope

- Explicitly call out what this feature does *not* cover, to keep the architect agent from over-scoping.
