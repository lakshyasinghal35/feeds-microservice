# Skill: Add a Unit Test

Used by: `ai/agents/06-testing.md`

## Steps

1. Location: `test/java/.../unit/{layer}/`, mirroring the package of the class under test (e.g. `unit/service/OrderServiceTest`).
2. `@ExtendWith(MockitoExtension.class)` on the class — no Spring context.
3. Mock all dependencies with `@Mock`; inject them into the class under test with `@InjectMocks`.
4. One behavior per test method; name it so the behavior is obvious (`create_throwsDuplicateEmail_whenEmailAlreadyExists`).
5. Arrange/Act/Assert structure, with a blank line between each section for readability.
6. Use AssertJ (`assertThat(...)`) instead of raw JUnit asserts.
7. Verify interactions with mocks only when the interaction itself is the behavior being tested (`verify(repository).save(any())`), not on every test.
8. Cover: the happy path, each validation/business-rule failure, and boundary conditions (empty lists, nulls where legal, zero/negative numbers where relevant).

## Example shape

```java
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock OrderMapper orderMapper;
    @InjectMocks OrderService orderService;

    @Test
    void getById_throwsOrderNotFound_whenOrderDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getById(id))
                .isInstanceOf(OrderNotFoundException.class);
    }
}
```
