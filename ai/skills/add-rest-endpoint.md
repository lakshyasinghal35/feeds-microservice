# Skill: Add a REST Endpoint

Used by: `ai/agents/02-api-designer.md`

## Steps

1. Controller class under `controller/`, named `{Resource}Controller`, annotated `@RestController @RequestMapping("/api/v1/{resource-plural}")`.
2. Constructor-inject the service the controller delegates to.
3. Map verbs to operations:
   - `POST /` — create, returns `201` + `Location` header + created resource DTO.
   - `GET /{id}` — read one, `200` or `404`.
   - `GET /` — list, `200`, accepts `Pageable`, returns `Page<ResponseDto>`.
   - `PUT /{id}` or `PATCH /{id}` — update, `200`.
   - `DELETE /{id}` — delete, `204`.
4. Annotate request bodies with `@Valid @RequestBody CreateXRequest request`.
5. Add springdoc annotations: `@Operation(summary = "...")`, `@ApiResponse(responseCode = "...", description = "...")` for each meaningful outcome.
6. Method body should be a thin delegation: parse input (already done by Spring), call one service method, wrap result in `ResponseEntity` with the right status.
7. Do not catch exceptions here — let them propagate to the global `@RestControllerAdvice` handler.

## Example shape

```java
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create an order")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/orders/" + created.id()))
                .body(created);
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable UUID id) {
        return orderService.getById(id);
    }

    @GetMapping
    public Page<OrderResponse> list(@ParameterObject Pageable pageable) {
        return orderService.list(pageable);
    }
}
```
