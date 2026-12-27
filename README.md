# Feeds Microservice

A Spring Boot service that receives odds changes and bet settlements from two feed providers, converts them into one internal format, and sends them to a mocked message queue. It supports the 1X2 market (home win, draw, away win).

## Requirements

- Java 21
- Internet access for the first build, to download Maven and the dependencies

You don't need to install Maven, a database or a message broker. To [run with Docker](#run-with-docker), you need only Docker and internet access.

## Run

Each provider has its own API key, and the service doesn't start without both. For local use, generate them once per terminal:

```bash
export PROVIDER_ALPHA_API_KEY=$(openssl rand -hex 32)
export PROVIDER_BETA_API_KEY=$(openssl rand -hex 32)
```

Then start the service:

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`. The service listens on port 8080.

To build and run a jar instead:

```bash
./mvnw clean package
java -jar target/feeds-microservice-1.0.0.jar
```

### Run with Docker

```bash
docker build -t feeds-microservice .
docker run --rm -p 8080:8080 \
  -e PROVIDER_ALPHA_API_KEY -e PROVIDER_BETA_API_KEY \
  feeds-microservice
```

Each `-e` without a value passes on the key you exported.

The image build skips the tests, so run `./mvnw verify` first. To use another port, change the first number, for example `-p 9090:8080`. For JSON logs, add `-e SPRING_PROFILES_ACTIVE=prod` before the image name.

### Configuration

| Environment variable | Purpose | Default |
|---|---|---|
| `PROVIDER_ALPHA_API_KEY` | ProviderAlpha's API key, at least 32 characters | None, required |
| `PROVIDER_BETA_API_KEY` | ProviderBeta's API key, at least 32 characters and different from ProviderAlpha's | None, required |
| `SERVER_PORT` | HTTP port | `8080` |
| `SPRING_PROFILES_ACTIVE` | Set to `prod` for JSON logs | Not set (readable logs) |

For example, `SERVER_PORT=9090 ./mvnw spring-boot:run`.

## Test

```bash
./mvnw verify
```

## API

| Endpoint | Accepts |
|---|---|
| `POST /provider-alpha/feed` | ProviderAlpha odds changes and settlements |
| `POST /provider-beta/feed` | ProviderBeta odds changes and settlements |

Each provider sends its own key in the `X-API-Key` header, and that key works only on its own endpoint. See [Authentication](#authentication).

Each request holds one message, sent as `application/json`. A valid message returns `202 Accepted` with an empty body.

The mock queue is the service's log. Each standard message appears there as JSON, on a line that contains `Published to queue:`. With JSON logs, that text is inside the line's `message` field.

### Try it

Start the service, then send any of these requests from a terminal that has the same two keys.

**ProviderAlpha odds change**

```bash
curl -i http://localhost:8080/provider-alpha/feed \
  -H "X-API-Key: $PROVIDER_ALPHA_API_KEY" \
  -H 'Content-Type: application/json' \
  -d '{"msg_type": "odds_update", "event_id": "ev123", "values": {"1": 2.0, "X": 3.1, "2": 3.8}}'
```

**ProviderAlpha settlement**

```bash
curl -i http://localhost:8080/provider-alpha/feed \
  -H "X-API-Key: $PROVIDER_ALPHA_API_KEY" \
  -H 'Content-Type: application/json' \
  -d '{"msg_type": "settlement", "event_id": "ev123", "outcome": "1"}'
```

**ProviderBeta odds change**

```bash
curl -i http://localhost:8080/provider-beta/feed \
  -H "X-API-Key: $PROVIDER_BETA_API_KEY" \
  -H 'Content-Type: application/json' \
  -d '{"type": "ODDS", "event_id": "ev456", "odds": {"home": 1.95, "draw": 3.2, "away": 4.0}}'
```

**ProviderBeta settlement**

```bash
curl -i http://localhost:8080/provider-beta/feed \
  -H "X-API-Key: $PROVIDER_BETA_API_KEY" \
  -H 'Content-Type: application/json' \
  -d '{"type": "SETTLEMENT", "event_id": "ev456", "result": "away"}'
```

The [Postman collection](postman/feeds-microservice.postman_collection.json) has more valid and invalid requests for both providers. Set its `providerAlphaApiKey` and `providerBetaApiKey` variables first.

### Authentication

- Every path needs a key except `/actuator/health` and the paths under it.
- A missing or unknown key gets a `401`. A valid key on any path it isn't meant for gets a `403`. Neither publishes anything.
- To change a key, set the new value and restart the service. The old key stops working at once, so agree the time with the provider.
- Keys are sent as plain text, so put the service behind HTTPS anywhere but on your own machine.

### Errors

An invalid message is never published. The response is a `ProblemDetail` (RFC 7807) whose `detail` names the problem:

```json
{
  "detail": "values.2 is required",
  "instance": "/provider-alpha/feed",
  "status": 400,
  "title": "Bad Request",
  "errorCode": "INVALID_FEED_MESSAGE",
  "requestId": "3e0c9b52-6d0f-4c0e-9f57-0a4f4f1f7c11"
}
```

| Status | When |
|---|---|
| `400` | The JSON is malformed or the body is empty |
| `400` | The message type is missing or unknown |
| `400` | `event_id` is missing, blank or longer than 100 characters |
| `400` | An odds message lacks any of the three odds, or one is not a number greater than 1 and at most 10,000 |
| `400` | A settlement's outcome is missing or unknown |
| `401` | The `X-API-Key` header is missing or its key is unknown |
| `403` | The key is valid, but not for this path |
| `415` | The `Content-Type` is not `application/json` |

Every `400` has the `errorCode` `INVALID_FEED_MESSAGE`. Use it rather than the text of `detail`, whose wording may change. Other errors have no `errorCode`.

Types and outcomes are matched exactly, including case. Unknown extra fields are ignored, including inside the odds, so a provider can add a field without breaking the feed.

## Standard message format

Both message types share these fields:

| Field | Description |
|---|---|
| `messageId` | UUID generated by this service |
| `type` | `ODDS_CHANGE` or `BET_SETTLEMENT` |
| `provider` | `PROVIDER_ALPHA` or `PROVIDER_BETA` |
| `eventId` | The provider's event id, unchanged |
| `market` | Always `MATCH_RESULT_1X2` |
| `receivedAt` | When the service processed the message, in UTC (ISO 8601) |

`ODDS_CHANGE` adds `odds`, with all three selections:

```json
{
  "messageId": "6f1c2f0e-0f0b-4a53-9a34-3f0f6d3c9b11",
  "type": "ODDS_CHANGE",
  "provider": "PROVIDER_ALPHA",
  "eventId": "ev123",
  "market": "MATCH_RESULT_1X2",
  "receivedAt": "2026-01-01T12:00:00Z",
  "odds": { "HOME": 2.0, "DRAW": 3.1, "AWAY": 3.8 }
}
```

`BET_SETTLEMENT` adds `outcome`, the winning selection:

```json
{
  "messageId": "0b8a7c52-7a0e-4f0e-8a55-5b7f0c1d2e33",
  "type": "BET_SETTLEMENT",
  "provider": "PROVIDER_BETA",
  "eventId": "ev456",
  "market": "MATCH_RESULT_1X2",
  "receivedAt": "2026-01-01T12:00:00Z",
  "outcome": "AWAY"
}
```

### Provider mapping

| Standard | ProviderAlpha | ProviderBeta |
|---|---|---|
| Type field | `msg_type` | `type` |
| `ODDS_CHANGE` | `odds_update` | `ODDS` |
| `BET_SETTLEMENT` | `settlement` | `SETTLEMENT` |
| `eventId` | `event_id` | `event_id` |
| `odds` | `values` | `odds` |
| `outcome` | `outcome` | `result` |
| `HOME` | `1` | `home` |
| `DRAW` | `X` | `draw` |
| `AWAY` | `2` | `away` |

## Health and logging

| Endpoint | Purpose |
|---|---|
| `GET /actuator/health` | Overall health |
| `GET /actuator/health/liveness` | Liveness probe |
| `GET /actuator/health/readiness` | Readiness probe |

Each returns `200` with status `UP` while the service is healthy. They need no API key. No other Actuator endpoint is exposed.

```bash
curl -i http://localhost:8080/actuator/health
```

To write each log line as a JSON object in Elastic Common Schema (ECS) format, use the `prod` profile:

```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run
```

Maven's own output is still plain text. Run the jar for a log that is only JSON.

Every request has an id, so you can match a response to its log lines. It is returned in the `X-Request-Id` header and appears as `requestId` in the logs and error bodies. You can send your own `X-Request-Id` of up to 64 letters, digits, dots, underscores or hyphens. Anything else is replaced with a new id.

A rejected message is logged once at `WARN` with the reason, but without the request body.

## Design

```
Controller (one per provider) -> FeedService -> FeedMapper (one per provider) -> MessagePublisher
```

- **Adding a provider** takes a request class, a mapper, a controller, a new `Provider` value, an API key and an access rule in `SecurityConfig`. Without the rule, its endpoint refuses every request. The existing providers' code doesn't change.
- **The queue is mocked** by `LoggingMessagePublisher`. To use a real broker, replace it with another implementation of `MessagePublisher`.
- **Odds use `BigDecimal`** to avoid floating-point rounding.

## Assumptions and scope

- Event ids may overlap between providers, so each standard message includes its provider.
- Duplicate and out-of-order messages are passed on as they arrive.
- Nothing is stored. Retries and delivery guarantees are out of scope.

## Project documents

- [Feature spec](ai/specs/features/feed-standardization.md) and [design note](ai/specs/features/feed-standardization-design.md)
- [AI agents and standards](ai/README.md) used to build this project
