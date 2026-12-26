# Skill: Add a Request/Response DTO

Used by: `ai/agents/02-api-designer.md`

## Steps

1. Requests go in `dto/request/`, responses in `dto/response/`. Never reuse one record for both directions, even if fields overlap today.
2. Implement as a Java `record` — immutable, concise, free `equals`/`hashCode`/`toString`.
3. Name with intent: `CreateOrderRequest`, `UpdateOrderRequest`, `OrderResponse` — not a generic `OrderDto` used everywhere.
4. Request DTOs: annotate fields with Bean Validation (`@NotBlank`, `@Email`, `@Positive`, `@Size`, etc.). These are structural checks only — business-rule checks (uniqueness, state) belong in the service layer, not here.
5. Response DTOs: include only what the client needs; never expose internal-only fields (e.g. soft-delete flags, internal audit metadata) unless intentionally part of the contract.
6. For paginated lists, return `Page<ResponseDto>` (Spring wraps it appropriately) or a custom `PagedResponse<T>` wrapper if you need a different envelope shape — pick one convention and use it everywhere.
7. Nested objects inside a DTO are also records, not entities.

## Example shape

```java
public record CreateOrderRequest(
        @NotBlank @Email String customerEmail,
        @NotEmpty List<@Valid OrderItemRequest> items
) {}

public record OrderResponse(
        UUID id,
        String customerEmail,
        OrderStatus status,
        Instant createdAt
) {}
```
