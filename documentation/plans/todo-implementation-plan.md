# Todo Entity & CRUD Operations - Implementation Plan

## Overview
This document outlines the implementation plan for completing the Todo entity and all CRUD (Create, Read, Update, Delete) operations. The plan covers both backend (Java/Spring Boot) and frontend (Next.js) implementations, ensuring alignment with the data model and business requirements.

## Current State Analysis

### ✅ Already Implemented
- **Domain Model**: Basic `Todo` class with `id`, `ownerId`, `title`, `completed`, `version`
- **Repository Layer**: `TodoRepository` interface and `JpaTodoRepositoryAdapter` implementation
- **Application Service**: `TodoApplicationService` with `create()` and `list()` methods
- **API Controller**: `TodoController` with GET (list) and POST (create) endpoints
- **Database Migration**: Basic `todos` table with core fields
- **JPA Entity**: `TodoEntity` with basic mapping
- **Domain Events**: `TodoCreated` event publishing

### ❌ Missing/Incomplete
- **Domain Model**: Missing fields (`scheduled_date`, `estimated_minutes`, `priority`, `created_at`, `updated_at`)
- **Database Schema**: Missing columns in migration script
- **JPA Entity**: Missing field mappings
- **CRUD Operations**: Missing UPDATE, DELETE, and GET by ID
- **Query Operations**: Missing day-based queries (`scheduled_date` filtering)
- **Validation**: Missing field-level validations
- **Error Handling**: Missing proper error responses for not found scenarios
- **Optimistic Locking**: Missing version conflict handling

## Implementation Phases

### Phase 1: Complete Domain Model & Database Schema

#### 1.1 Update Database Migration
**File**: `dobee-server/src/main/resources/db/migration/V1__create_todos.sql`

**Tasks**:
- [ ] Add `scheduled_date` column (DATE, NOT NULL, INDEX)
- [ ] Add `estimated_minutes` column (INTEGER, NULLABLE)
- [ ] Add `priority` column (VARCHAR(10), NOT NULL, CHECK constraint, DEFAULT 'MEDIUM')
- [ ] Add `created_at` column (TIMESTAMP WITH TIME ZONE, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- [ ] Add `updated_at` column (TIMESTAMP WITH TIME ZONE, NOT NULL, DEFAULT CURRENT_TIMESTAMP)
- [ ] Create composite index on `(owner_id, scheduled_date)` for efficient day queries
- [ ] Create index on `created_at` for sorting
- [ ] Add CHECK constraint for priority values ('HIGH', 'MEDIUM', 'LOW')

**Note**: We will update the existing V1 migration to include all required fields.

#### 1.2 Update Domain Model
**File**: `dobee-server/src/main/java/com/dobee/server/domain/todo/Todo.java`

**Tasks**:
- [ ] Add `scheduledDate` field (LocalDate)
- [ ] Add `estimatedMinutes` field (Integer, nullable)
- [ ] Add `priority` field (enum: Priority enum or String)
- [ ] Add `createdAt` field (Instant)
- [ ] Add `updatedAt` field (Instant)
- [ ] Update constructor to include new fields
- [ ] Add getters and setters for new fields
- [ ] Add validation logic (title not empty, estimatedMinutes positive if not null)
- [ ] Consider creating a `Priority` enum class

**Design Decisions**:
- Use `LocalDate` for `scheduledDate` (matches DATE in database)
- Use `Instant` for timestamps (UTC, matches TIMESTAMP WITH TIME ZONE)
- Use nullable `Integer` for `estimatedMinutes` (allows NULL in database)
- Consider enum vs String for priority (enum is type-safe, but String is more flexible)

#### 1.3 Update JPA Entity
**File**: `dobee-server/src/main/java/com/dobee/server/infrastructure/todo/TodoEntity.java`

**Tasks**:
- [ ] Add `scheduledDate` field with `@Column` mapping
- [ ] Add `estimatedMinutes` field with `@Column` mapping
- [ ] Add `priority` field with `@Column` mapping
- [ ] Add `createdAt` field with `@Column` and `@CreationTimestamp` or manual handling
- [ ] Add `updatedAt` field with `@Column` and `@UpdateTimestamp` or manual handling
- [ ] Update entity-to-domain and domain-to-entity mapping methods

**Design Decisions**:
- Use `@CreationTimestamp` and `@UpdateTimestamp` from Hibernate (if available) or handle manually
- Map `LocalDate` to `@Column(name = "scheduled_date")`
- Map `Instant` to `@Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")`

#### 1.4 Update Repository Adapter
**File**: `dobee-server/src/main/java/com/dobee/server/infrastructure/todo/JpaTodoRepositoryAdapter.java`

**Tasks**:
- [ ] Update `toEntity()` method to map new fields
- [ ] Update `toDomain()` method to map new fields
- [ ] Ensure proper handling of nullable fields

### Phase 2: Complete CRUD Operations

#### 2.1 Extend Repository Interface
**File**: `dobee-server/src/main/java/com/dobee/server/application/ports/TodoRepository.java`

**Tasks**:
- [ ] Add `void delete(String id)` method
- [ ] Add `List<Todo> findByOwnerAndScheduledDate(String ownerId, LocalDate scheduledDate)` method
- [ ] Add `List<Todo> findByOwnerAndScheduledDateBetween(String ownerId, LocalDate startDate, LocalDate endDate)` method
- [ ] Consider adding `boolean existsById(String id)` for validation

#### 2.2 Implement Repository Methods
**File**: `dobee-server/src/main/java/com/dobee/server/infrastructure/todo/JpaTodoRepositoryAdapter.java`

**Tasks**:
- [ ] Implement `delete()` method
- [ ] Implement `findByOwnerAndScheduledDate()` method
- [ ] Implement `findByOwnerAndScheduledDateBetween()` method
- [ ] Update `SpringDataTodoJpaRepository` interface with new query methods

**File**: `dobee-server/src/main/java/com/dobee/server/infrastructure/todo/SpringDataTodoJpaRepository.java`

**Tasks**:
- [ ] Add `void deleteById(String id)` (inherited from JpaRepository)
- [ ] Add `Page<TodoEntity> findByOwnerIdAndScheduledDate(String ownerId, LocalDate scheduledDate, Pageable pageable)`
- [ ] Add `List<TodoEntity> findByOwnerIdAndScheduledDateBetween(String ownerId, LocalDate startDate, LocalDate endDate, Sort sort)`

#### 2.3 Extend Application Service
**File**: `dobee-server/src/main/java/com/dobee/server/application/services/TodoApplicationService.java`

**Tasks**:
- [ ] Add `Todo getById(String id, String ownerId)` method
  - Validate todo exists
  - Validate ownership
  - Return todo or throw exception
- [ ] Add `Todo update(String id, String ownerId, TodoUpdateRequest request)` method
  - Validate todo exists
  - Validate ownership
  - Apply optimistic locking (check version)
  - Update fields (title, completed, scheduledDate, priority, estimatedMinutes)
  - Increment version
  - Update `updatedAt` timestamp
  - Publish domain events if needed (e.g., `TodoUpdated`, `TodoCompleted`)
- [ ] Add `void delete(String id, String ownerId)` method
  - Validate todo exists
  - Validate ownership
  - Delete todo
  - Publish domain events if needed (e.g., `TodoDeleted`)
- [ ] Add `List<Todo> findByScheduledDate(String ownerId, LocalDate scheduledDate)` method
  - Query todos for specific date
  - Return sorted list (by created_at ASC)
- [ ] Add `List<Todo> findByScheduledDateRange(String ownerId, LocalDate startDate, LocalDate endDate)` method
  - Query todos for date range
  - Useful for day navigation
- [ ] Update `create()` method to:
  - Set `scheduledDate` (default to today if not provided)
  - Set `priority` (default to MEDIUM if not provided)
  - Set `createdAt` and `updatedAt` timestamps
- [ ] Add cache eviction for update and delete operations

**Design Decisions**:
- Use `Optional<Todo>` or throw exceptions for not found scenarios
- Consider creating custom exceptions: `TodoNotFoundException`, `TodoAccessDeniedException`, `OptimisticLockException`
- Handle version conflicts gracefully (return 409 Conflict)

#### 2.4 Create Domain Events (if needed)
**Files**: 
- `dobee-server/src/main/java/com/dobee/server/domain/todo/TodoUpdated.java`
- `dobee-server/src/main/java/com/dobee/server/domain/todo/TodoDeleted.java`
- `dobee-server/src/main/java/com/dobee/server/domain/todo/TodoCompleted.java` (optional)

**Tasks**:
- [ ] Create event classes following the pattern of `TodoCreated`
- [ ] Publish events in application service methods

#### 2.5 Extend API Controller
**File**: `dobee-server/src/main/java/com/dobee/server/api/v1/TodoController.java`

**Tasks**:
- [ ] Add `GET /api/v1/todos/{id}` endpoint
  - Return single todo
  - Return 404 if not found
  - Validate ownership (return 403 if not owner)
- [ ] Add `PUT /api/v1/todos/{id}` endpoint
  - Full update (replace entire resource)
  - Return 404 if not found
  - Return 403 if not owner
  - Return 409 if version conflict
  - Return updated todo
- [ ] Add `PATCH /api/v1/todos/{id}` endpoint (or enhance existing)
  - Partial update (merge-patch or JSON patch)
  - Support updating: title, completed, scheduledDate, priority, estimatedMinutes
  - Return 404 if not found
  - Return 403 if not owner
  - Return 409 if version conflict
  - Return updated todo
- [ ] Add `DELETE /api/v1/todos/{id}` endpoint
  - Delete todo
  - Return 204 No Content on success
  - Return 404 if not found
  - Return 403 if not owner
- [ ] Add `GET /api/v1/todos?date={date}` query parameter
  - Filter by scheduled_date
  - Support date format: YYYY-MM-DD
  - Return todos for specific date
- [ ] Add `GET /api/v1/todos?startDate={date}&endDate={date}` query parameters
  - Filter by date range
  - Useful for day navigation
- [ ] Create request DTOs:
  - `TodoUpdateRequest` (for PUT)
  - `TodoPatchRequest` (for PATCH)
- [ ] Add validation annotations to request DTOs
- [ ] Add proper error responses following Problem Details format
- [ ] Remove or complete the existing merge-patch placeholder

**Design Decisions**:
- Use `@PathVariable` for ID
- Use `@RequestHeader("X-User-Id")` for owner ID (or extract from auth token)
- Follow RESTful conventions (GET, POST, PUT, PATCH, DELETE)
- Use appropriate HTTP status codes (200, 201, 204, 404, 403, 409)
- Consider using `@PreAuthorize` or custom security annotations

### Phase 3: Validation & Error Handling

#### 3.1 Add Validation
**Tasks**:
- [ ] Add `@NotBlank` validation for title in request DTOs
- [ ] Add `@Min(1)` validation for estimatedMinutes (if provided)
- [ ] Add `@NotNull` validation for scheduledDate (if required)
- [ ] Add custom validation for priority enum values
- [ ] Add validation in domain model (title not empty)
- [ ] Add validation in application service (business rules)

#### 3.2 Error Handling
**Tasks**:
- [ ] Create custom exceptions:
  - `TodoNotFoundException` (extends `RuntimeException`)
  - `TodoAccessDeniedException` (extends `RuntimeException`)
  - `OptimisticLockException` (or use Spring's)
- [ ] Add exception handlers in `ProblemDetailsHandler` or create `@ControllerAdvice`
- [ ] Map exceptions to appropriate HTTP status codes:
  - `TodoNotFoundException` → 404 Not Found
  - `TodoAccessDeniedException` → 403 Forbidden
  - `OptimisticLockException` → 409 Conflict
- [ ] Return Problem Details format for errors

### Phase 4: Testing

#### 4.1 Unit Tests
**Tasks**:
- [ ] Test `TodoApplicationService` methods:
  - `create()` with all fields
  - `getById()` with valid/invalid IDs
  - `update()` with optimistic locking
  - `delete()` with ownership validation
  - `findByScheduledDate()` and `findByScheduledDateRange()`
- [ ] Test `TodoController` endpoints:
  - All CRUD operations
  - Error scenarios (404, 403, 409)
  - Validation failures
- [ ] Test repository adapter mapping methods

#### 4.2 Integration Tests
**Tasks**:
- [ ] Test database operations with real database (Testcontainers)
- [ ] Test full request/response cycle
- [ ] Test optimistic locking behavior
- [ ] Test cache eviction

### Phase 5: Frontend Integration (Next.js)

#### 5.1 Update API Route Handlers
**File**: `dobee-client/src/app/api/v1/todos/route.ts`

**Tasks**:
- [ ] Enhance GET handler to support date filtering
- [ ] Add query parameter parsing for `date`, `startDate`, `endDate`
- [ ] Forward query parameters to backend API

**File**: `dobee-client/src/app/api/v1/todos/[id]/route.ts` (create if needed)

**Tasks**:
- [ ] Create GET handler for single todo
- [ ] Create PUT handler for full update
- [ ] Create PATCH handler for partial update
- [ ] Create DELETE handler
- [ ] Add proper error handling and status codes

#### 5.2 Update Client Service
**File**: `dobee-client/src/lib/todos/service.ts`

**Tasks**:
- [ ] Add `getTodoById(id: string): Promise<Todo>` function
- [ ] Add `updateTodo(id: string, data: TodoUpdate): Promise<Todo>` function
- [ ] Add `deleteTodo(id: string): Promise<void>` function
- [ ] Add `listTodosByDate(date: string): Promise<Todo[]>` function
- [ ] Add `listTodosByDateRange(startDate: string, endDate: string): Promise<Todo[]>` function
- [ ] Update `createTodo()` to include new fields (scheduledDate, priority, etc.)
- [ ] Update type definitions in `types.ts` to include all fields

#### 5.3 Update Type Definitions
**File**: `dobee-client/src/lib/todos/types.ts`

**Tasks**:
- [ ] Add `scheduledDate: string` (ISO date format)
- [ ] Add `estimatedMinutes: number | null`
- [ ] Add `priority: 'HIGH' | 'MEDIUM' | 'LOW'`
- [ ] Add `createdAt: string` (ISO timestamp)
- [ ] Add `updatedAt: string` (ISO timestamp)
- [ ] Create `TodoUpdate` type for update operations
- [ ] Create `TodoCreate` type with optional fields

## Implementation Checklist

### Backend (Java/Spring Boot)

#### Domain & Infrastructure
- [ ] Update database migration with all fields
- [ ] Update `Todo` domain model with all fields
- [ ] Create `Priority` enum (optional)
- [ ] Update `TodoEntity` JPA entity with all fields
- [ ] Update repository adapter mapping methods
- [ ] Add new repository query methods

#### Application Service
- [ ] Implement `getById()` method
- [ ] Implement `update()` method with optimistic locking
- [ ] Implement `delete()` method
- [ ] Implement `findByScheduledDate()` method
- [ ] Implement `findByScheduledDateRange()` method
- [ ] Update `create()` method with new fields
- [ ] Add cache eviction for update/delete

#### API Layer
- [ ] Add GET `/api/v1/todos/{id}` endpoint
- [ ] Add PUT `/api/v1/todos/{id}` endpoint
- [ ] Add PATCH `/api/v1/todos/{id}` endpoint
- [ ] Add DELETE `/api/v1/todos/{id}` endpoint
- [ ] Add date filtering to GET `/api/v1/todos` endpoint
- [ ] Create request DTOs (TodoUpdateRequest, TodoPatchRequest)
- [ ] Add validation annotations

#### Error Handling
- [ ] Create custom exceptions
- [ ] Add exception handlers
- [ ] Map exceptions to HTTP status codes

#### Testing
- [ ] Write unit tests for service layer
- [ ] Write unit tests for controller layer
- [ ] Write integration tests

### Frontend (Next.js)

#### API Routes
- [ ] Create `[id]/route.ts` for single todo operations
- [ ] Update main `route.ts` for date filtering
- [ ] Add proper error handling

#### Client Service
- [ ] Add `getTodoById()` function
- [ ] Add `updateTodo()` function
- [ ] Add `deleteTodo()` function
- [ ] Add `listTodosByDate()` function
- [ ] Add `listTodosByDateRange()` function
- [ ] Update `createTodo()` with new fields

#### Types
- [ ] Update `Todo` type with all fields
- [ ] Create `TodoUpdate` type
- [ ] Create `TodoCreate` type

## Dependencies & Considerations

### Database Migration Strategy
- **Decision**: Update the existing V1 migration to include all required fields
- **Approach**: Modify `V1__create_todos.sql` to add all missing columns and constraints

### Priority Field Implementation
- **Option 1**: Use String with CHECK constraint (current data model approach)
- **Option 2**: Use Java enum with JPA converter
- **Recommendation**: Use Java enum for type safety, with JPA converter to map to String in database

### Timestamp Handling
- **Decision**: Use `@CreationTimestamp` and `@UpdateTimestamp` or handle manually?
- **Recommendation**: Use Hibernate annotations if available, otherwise handle in application service

### Optimistic Locking
- **Implementation**: Check version in update method
- **Error Response**: Return 409 Conflict with current version
- **Frontend**: Handle 409 by refreshing and retrying

### Date Format
- **Backend**: Use `LocalDate` (Java) and DATE (PostgreSQL)
- **API**: Use ISO 8601 format (YYYY-MM-DD) in JSON
- **Frontend**: Use ISO date strings

## Risk Assessment

### High Risk
- **Database Migration**: Risk of breaking existing data if migration is incorrect
  - **Mitigation**: Test migration on development database first
- **Optimistic Locking**: Risk of losing updates if not handled correctly
  - **Mitigation**: Thorough testing of concurrent update scenarios

### Medium Risk
- **Field Mapping**: Risk of incorrect mapping between domain, entity, and database
  - **Mitigation**: Comprehensive unit tests for mapping methods
- **Date Handling**: Risk of timezone issues
  - **Mitigation**: Use UTC consistently, use `Instant` for timestamps

### Low Risk
- **API Changes**: Risk of breaking frontend if API contract changes
  - **Mitigation**: Update frontend in parallel, maintain backward compatibility where possible

## Success Criteria

- [ ] All CRUD operations (Create, Read, Update, Delete) are fully implemented
- [ ] All fields from data model are present in domain model and database
- [ ] Day-based queries work correctly for frontend navigation
- [ ] Optimistic locking prevents lost updates
- [ ] Proper error handling with appropriate HTTP status codes
- [ ] All operations are covered by tests
- [ ] Frontend can successfully perform all CRUD operations
- [ ] Documentation is updated (API docs, data dictionary)

## Timeline Estimate

- **Phase 1** (Domain & Schema): 2-3 hours
- **Phase 2** (CRUD Operations): 4-6 hours
- **Phase 3** (Validation & Errors): 2-3 hours
- **Phase 4** (Testing): 3-4 hours
- **Phase 5** (Frontend): 2-3 hours

**Total Estimate**: 13-19 hours

## Next Steps

1. Review and approve this implementation plan
2. Decide on Priority implementation (String vs Enum)
3. Start with Phase 1 (Domain & Schema) - update V1 migration
4. Proceed sequentially through phases
5. Test each phase before moving to the next

## Notes

- This plan assumes the existing authentication/authorization system provides `X-User-Id` header
- Consider adding OpenAPI/Swagger documentation for new endpoints
- Consider adding request/response logging for debugging
- Consider adding metrics for CRUD operations
- Future enhancements: soft delete, audit trail, bulk operations

