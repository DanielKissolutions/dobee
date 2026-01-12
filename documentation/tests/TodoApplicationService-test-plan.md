## TodoApplicationService – Unit Test Plan

**Target class**: `com.dobee.server.application.services.TodoApplicationService`  
**Methods covered**: `create(String ownerId, String title)`, `list(String ownerId, int page, int size)`

### 1. Test Scope and Approach

- **Scope**: Pure unit tests for `TodoApplicationService`, isolating it from persistence and Spring infrastructure.
- **Isolation strategy**:
  - Mock `TodoRepository`.
  - Mock `ApplicationEventPublisher`.
  - Instantiate `TodoApplicationService` directly with mocks (no Spring context).
- **Frameworks**:
  - JUnit 5 (`@Test`, `@BeforeEach`).
  - Mockito (or similar) for mocks, stubbing, and verifications.

### 2. Method: create(String ownerId, String title)

**Behavior summary**

- Creates a new `Todo` with:
  - A generated `id` (`UUID.randomUUID().toString()`).
  - The provided `ownerId` and `title`.
  - `completed = false`.
  - `version = 0`.
- Persists the `Todo` via `repository.save(todo)`.
- Publishes a `TodoCreated` domain event with the created todo’s `id` and `ownerId` using `events.publishEvent(new TodoCreated(todo.getId(), ownerId))`.
- Returns the created `Todo`.
- Is annotated with `@Transactional` and `@CacheEvict`, but these aspects are out of scope for pure unit tests (they can be covered in integration tests).

#### 2.1. Test Cases

- **TC-CREATE-001 – Successful creation of a todo**
  - **Preconditions**:
    - Valid `ownerId` (non-null, non-empty).
    - Valid `title` (non-null, non-empty).
  - **Input**:
    - `ownerId = "owner-123"`, `title = "My first task"`.
  - **Stubbing**:
    - `repository.save(any(Todo.class))` returns the same instance it receives (or a copy with the same fields).
  - **Assertions**:
    - Returned `Todo` is not `null`.
    - `todo.getId()` is not `null` or empty.
    - `todo.getOwnerId()` equals `"owner-123"`.
    - `todo.getTitle()` equals `"My first task"`.
    - `todo.isCompleted()` is `false`.
    - `todo.getVersion()` is `0`.
  - **Verifications**:
    - `repository.save(todo)` is called exactly once with a `Todo` matching the above properties (except `id` which is generated).
    - `events.publishEvent(new TodoCreated(todo.getId(), "owner-123"))` is called exactly once, and the published event’s `todoId` and `ownerId` match the returned `Todo`.

- **TC-CREATE-002 – Generated ID uniqueness per call (soft check)**
  - **Preconditions**: Valid `ownerId` and `title`.
  - **Input**:
    - Call `create("owner-123", "Task A")` twice.
  - **Stubbing**:
    - Same as TC-CREATE-001.
  - **Assertions**:
    - Both returned `Todo` instances have non-null, non-empty `id`s.
    - The two IDs are not equal (best-effort sanity check).
  - **Verifications**:
    - `repository.save` is called twice.
    - `events.publishEvent` is called twice with events whose `todoId`s match the respective returned todos.

- **TC-CREATE-003 – Propagate repository exceptions**
  - **Preconditions**: Valid `ownerId` and `title`.
  - **Input**:
    - `ownerId = "owner-123"`, `title = "Task that triggers error"`.
  - **Stubbing**:
    - `repository.save(any(Todo.class))` throws a runtime exception (e.g., `new RuntimeException("DB error")`).
  - **Assertions**:
    - The `create` method throws the same exception.
  - **Verifications**:
    - `repository.save` is called once.
    - `events.publishEvent` is **never** called (ensuring no event is published when persistence fails).

- **TC-CREATE-004 – Propagate event publisher exceptions**
  - **Preconditions**: Valid `ownerId` and `title`.
  - **Input**:
    - `ownerId = "owner-123"`, `title = "Task with event error"`.
  - **Stubbing**:
    - `repository.save(any(Todo.class))` behaves normally.
    - `events.publishEvent(any(TodoCreated.class))` throws `new RuntimeException("Event error")`.
  - **Assertions**:
    - The `create` method throws the same exception.
  - **Verifications**:
    - `repository.save` is called once.
    - `events.publishEvent` is called once with the expected `TodoCreated` instance.

> Note: Validation of `ownerId`/`title` (e.g., null/blank handling) is not implemented in the current `TodoApplicationService` and is therefore **out of scope** for these unit tests. If such validation is later added, this plan should be extended with corresponding negative test cases.

### 3. Method: list(String ownerId, int page, int size)

**Behavior summary**

- Delegates to `repository.findByOwner(ownerId, page, size)`.
- Returns the resulting `List<Todo>`.
- Annotated with `@Transactional(readOnly = true)` and `@Cacheable`, but cache behavior will be validated in integration tests rather than unit tests.

#### 3.1. Test Cases

- **TC-LIST-001 – List returns todos from repository**
  - **Preconditions**:
    - Valid `ownerId`, `page`, and `size`.
  - **Input**:
    - `ownerId = "owner-123"`, `page = 0`, `size = 10`.
  - **Stubbing**:
    - `List<Todo> todos = List.of(new Todo("id-1", "owner-123", "Task 1", false, 0), new Todo("id-2", "owner-123", "Task 2", true, 1));`
    - `repository.findByOwner("owner-123", 0, 10)` returns `todos`.
  - **Assertions**:
    - Returned list is the same instance (or equal to) `todos`.
    - List size is 2 and contents match the stubbed `Todo` objects.
  - **Verifications**:
    - `repository.findByOwner("owner-123", 0, 10)` is called exactly once.

- **TC-LIST-002 – Empty result when repository returns no todos**
  - **Preconditions**:
    - Valid `ownerId`, `page`, and `size`.
  - **Input**:
    - `ownerId = "owner-123"`, `page = 1`, `size = 10`.
  - **Stubbing**:
    - `repository.findByOwner("owner-123", 1, 10)` returns `List.of()`.
  - **Assertions**:
    - Returned list is not `null`.
    - Returned list is empty.
  - **Verifications**:
    - `repository.findByOwner("owner-123", 1, 10)` is called exactly once.

- **TC-LIST-003 – Different paging arguments are forwarded correctly**
  - **Preconditions**:
    - Valid `ownerId`. Various `page`/`size` combinations.
  - **Input**:
    - Example: `ownerId = "owner-123"`, `page = 2`, `size = 5`.
  - **Stubbing**:
    - `repository.findByOwner("owner-123", 2, 5)` returns any `List<Todo>` (possibly empty).
  - **Assertions**:
    - Return value matches the stubbed list.
  - **Verifications**:
    - `repository.findByOwner("owner-123", 2, 5)` is called exactly once (verifying proper argument forwarding).

- **TC-LIST-004 – Propagate repository exceptions**
  - **Preconditions**: Valid `ownerId`, `page`, and `size`.
  - **Input**:
    - `ownerId = "owner-123"`, `page = 0`, `size = 10`.
  - **Stubbing**:
    - `repository.findByOwner("owner-123", 0, 10)` throws a runtime exception (e.g., `new RuntimeException("DB error")`).
  - **Assertions**:
    - The `list` method throws the same exception.
  - **Verifications**:
    - `repository.findByOwner("owner-123", 0, 10)` is called once.

> As with `create`, parameter validation (e.g., negative `page`/`size`, `ownerId` null/blank) is not implemented in the current service and is therefore not covered by these unit tests. If the service’s contract is extended to validate inputs, add corresponding negative test cases.

### 4. Test Class Skeleton

Below is a suggested structure for the unit test class (for reference when implementing the tests):

```java
class TodoApplicationServiceTest {

    private TodoRepository repository;
    private ApplicationEventPublisher events;
    private TodoApplicationService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TodoRepository.class);
        events = Mockito.mock(ApplicationEventPublisher.class);
        service = new TodoApplicationService(repository, events);
    }

    // Tests for create(...)

    // Tests for list(...)
}
```




