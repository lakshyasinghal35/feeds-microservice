# Skill: Add a MapStruct Mapper

Used by: `ai/agents/04-service-layer.md`

## Steps

1. Create an interface under `mapper/`, named `{Entity}Mapper`, annotated `@Mapper(componentModel = "spring")` so it's injectable as a Spring bean.
2. Define one method per conversion direction: `toEntity(CreateXRequest request)`, `toResponse(X entity)`. Don't overload a single generic `map()` method.
3. For fields that don't match 1:1 by name, use `@Mapping(source = "...", target = "...")`.
4. For fields the source doesn't have (e.g. `status` set by business logic, not by the request), use `@Mapping(target = "status", ignore = true)` and set it explicitly in the service.
5. Nested object graphs: let MapStruct compose mappers (declare the nested mapper in `uses = {...}`) rather than hand-writing nested conversion logic.
6. Do not put business logic in a mapper — it's a pure structural transformation.

## Example shape

```java
@Mapper(componentModel = "spring", uses = OrderItemMapper.class)
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    Order toEntity(CreateOrderRequest request);

    OrderResponse toResponse(Order order);
}
```
