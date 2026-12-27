# Design note: Feed standardization

Status: approved. Written by the architect agent from [`feed-standardization.md`](feed-standardization.md), which defines the message formats, provider mappings and error rules.

## Endpoints

- `POST /provider-alpha/feed`
- `POST /provider-beta/feed`

## Flow

```
Controller (one per provider) -> FeedService -> FeedMapper (one per provider) -> MessagePublisher
```

The mapper converts and checks the provider's message. `FeedService` publishes the result, so nothing is published when conversion fails.

## Domain

`OddsChangeMessage` and `BetSettlementMessage` are the two kinds of standard `FeedMessage`. They extend the abstract class `FeedMessage`, have no setters, and are not JPA entities, because nothing is stored.

## Packages under `com.sporty.feeds`

| Package | Contents | Owner |
|---|---|---|
| `controller` | One controller per provider | API designer |
| `dto.request` | One request class per provider | API designer |
| `exception` | Domain exception and the central error handler | API designer |
| `domain` | Standard messages and their enums | Domain and persistence |
| `mapper` | One mapper per provider and shared conversion code | Service layer |
| `service` | `FeedService` | Service layer |
| `queue` | `MessagePublisher` and its logging mock | Service layer |
| `security` | API key settings and the filter that checks them | Security |
| `config` | JSON, request id and access rules | Agent that needs the setting |

`queue` is not in `ai/standards/project-structure.md`. It keeps the mock separate from the business logic, so a real broker can replace it.

## Cross-cutting concerns

- **Security:** one API key per provider, checked by a filter before the controller. `SecurityConfig` holds the access rules, and refuses any path without one.
- **Transactions and persistence:** none.
- **Messaging:** mocked by logging, behind `MessagePublisher`.
- **Errors:** `ProblemDetail` responses from one `@RestControllerAdvice`.

The spec lists the agreed deviations from `ai/standards/`.
