# Skill: Add a Service Class

Used by: `ai/agents/04-service-layer.md`

## Steps

1. Create the class under `service/`, named `{Area}Service` (`OrderService`), annotated `@Service`.
2. Constructor-inject repositories, other services, and mappers. Use `@RequiredArgsConstructor` (Lombok) or an explicit constructor — no field injection.
3. Public methods represent business operations (`createOrder`, `cancelOrder`), not CRUD-mirroring passthroughs with no logic beyond calling the repository — if there truly is no logic, that's fine too, but keep the method meaningful to the domain.
4. Annotate mutating methods `@Transactional`; read-only methods `@Transactional(readOnly = true)` where it matters for performance.
5. Perform business-rule validation here: existence checks, uniqueness, state-transition legality. Throw a specific exception (`OrderNotFoundException`, `InvalidOrderStateException`) on failure.
6. Use the mapper (see `add-mapper.md`) to convert entities to response DTOs before returning.
7. Keep transactions short: no outbound HTTP calls, no slow I/O, inside a `@Transactional` method.
8. If the method needs to enforce authorization, add `@PreAuthorize(...)` here (coordinate with the Security agent) rather than duplicating checks in the controller.

## Example shape

```java
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        Order order = orderMapper.toEntity(request);
        order.setStatus(OrderStatus.PENDING);
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return orderMapper.toResponse(order);
    }
}
```
