# Data Dictionary

## Overview

This document serves as the authoritative reference for all database entities, fields, and their definitions in the Dobee application. It should be updated whenever schema changes are made.

**Last Updated**: 2024-01-XX  
**Version**: 1.0.0

---

## Table of Contents

1. [TODOS](#todos)
2. [CATEGORIES](#categories) (Planned - Phase 2)
3. [ESTIMATION_FEEDBACK](#estimation_feedback) (Planned - Phase 2)
4. [OUTBOX](#outbox) (Planned - Phase 2)

---

## TODOS

**Table Name**: `todos`  
**Purpose**: Core entity storing user tasks with day-based organization and AI-powered time estimates.  
**Phase**: 1 (Current)

### Field Definitions

| Field Name | Data Type | Constraints | Default | Nullable | Description |
|------------|-----------|-------------|---------|----------|-------------|
| `id` | VARCHAR(36) | PRIMARY KEY | - | NO | Unique identifier for the todo (UUID v4) |
| `owner_id` | VARCHAR(128) | NOT NULL, INDEX | - | NO | Identifier of the user who owns this todo (from authentication system) |
| `title` | VARCHAR(512) | NOT NULL | - | NO | The task title/description. Must not be empty (application-level validation) |
| `completed` | BOOLEAN | NOT NULL | `false` | NO | Whether the task has been completed |
| `scheduled_date` | DATE | NOT NULL, INDEX | - | NO | The date this task is scheduled for (used for day-based organization) |
| `estimated_minutes` | INTEGER | NULL | `NULL` | YES | AI-estimated duration in minutes. Must be positive when not NULL |
| `priority` | VARCHAR(10) | NOT NULL, CHECK IN ('HIGH','MEDIUM','LOW') | `'MEDIUM'` | NO | Priority level of the task |
| `version` | BIGINT | NOT NULL | `0` | NO | Optimistic locking version number (incremented on each update) |
| `created_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | `CURRENT_TIMESTAMP` | NO | When the todo was created (UTC timezone) |
| `updated_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | `CURRENT_TIMESTAMP` | NO | When the todo was last updated (UTC timezone) |

### Indexes

| Index Name | Type | Columns | Purpose |
|------------|------|---------|---------|
| `todos_pkey` | PRIMARY KEY | `id` | Unique identifier |
| `idx_todos_owner_id` | INDEX | `owner_id` | Fast lookups by owner |
| `idx_todos_scheduled_date` | INDEX | `scheduled_date` | Fast lookups by date |
| `idx_todos_owner_date` | COMPOSITE INDEX | `(owner_id, scheduled_date)` | Efficient day-based queries per user |
| `idx_todos_created_at` | INDEX | `created_at` | Sorting and ordering |

### Constraints

| Constraint Name | Type | Description |
|----------------|------|-------------|
| `todos_pkey` | PRIMARY KEY | Ensures `id` is unique |
| `todos_priority_check` | CHECK | `priority` must be one of: 'HIGH', 'MEDIUM', 'LOW' |

### Business Rules

1. **Title Validation**: The `title` field must not be empty (validated at application level)
2. **Estimated Minutes**: When `estimated_minutes` is not NULL, it must be a positive integer (validated at application level)
3. **Scheduled Date**: Should be a valid calendar date. Typically set to "today" when creating a new todo
4. **Version Control**: The `version` field is automatically incremented on updates for optimistic locking
5. **Audit Trail**: `created_at` is set once on creation; `updated_at` is updated on every modification

### Relationships

- **Owner**: Related to user via `owner_id` (external reference, no foreign key constraint)
- **Future**: May relate to `categories` table (Phase 2)
- **Future**: May have multiple `estimation_feedback` records (Phase 2)

### Sample Values

```sql
-- Example record
id: '550e8400-e29b-41d4-a716-446655440000'
owner_id: 'user-123'
title: 'Review project proposal'
completed: false
scheduled_date: '2024-01-15'
estimated_minutes: 45
priority: 'HIGH'
version: 0
created_at: '2024-01-15 09:30:00+00'
updated_at: '2024-01-15 09:30:00+00'
```

### Common Queries

```sql
-- Get todos for a user and specific date
SELECT * FROM todos 
WHERE owner_id = ? AND scheduled_date = ? 
ORDER BY created_at ASC;

-- Get todos for a date range
SELECT * FROM todos 
WHERE owner_id = ? AND scheduled_date BETWEEN ? AND ?
ORDER BY scheduled_date ASC, created_at ASC;
```

---

## CATEGORIES

**Table Name**: `categories`  
**Purpose**: User-defined categories for organizing todos with custom color coding.  
**Phase**: 2 (Planned)  
**Status**: Not yet implemented

### Field Definitions

| Field Name | Data Type | Constraints | Default | Nullable | Description |
|------------|-----------|-------------|---------|----------|-------------|
| `id` | VARCHAR(36) | PRIMARY KEY | - | NO | Unique identifier for the category (UUID v4) |
| `owner_id` | VARCHAR(128) | NOT NULL, INDEX | - | NO | Identifier of the user who owns this category |
| `name` | VARCHAR(128) | NOT NULL | - | NO | Category name (e.g., "Work", "Personal", "Health") |
| `color_code` | VARCHAR(7) | NULL | `NULL` | YES | Hex color code (e.g., "#3B82F6") for UI display |
| `created_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | `CURRENT_TIMESTAMP` | NO | When the category was created (UTC timezone) |

### Indexes

| Index Name | Type | Columns | Purpose |
|------------|------|---------|---------|
| `categories_pkey` | PRIMARY KEY | `id` | Unique identifier |
| `idx_categories_owner_id` | INDEX | `owner_id` | Fast lookups by owner |

### Constraints

| Constraint Name | Type | Description |
|----------------|------|-------------|
| `categories_pkey` | PRIMARY KEY | Ensures `id` is unique |

### Business Rules

1. **Unique Names**: Category names should be unique per user (application-level validation)
2. **Color Code Format**: When provided, `color_code` must be a valid hex color code (e.g., "#FF5733")

---

## ESTIMATION_FEEDBACK

**Table Name**: `estimation_feedback`  
**Purpose**: Track AI estimation accuracy to improve the estimation model over time.  
**Phase**: 2 (Planned)  
**Status**: Not yet implemented

### Field Definitions

| Field Name | Data Type | Constraints | Default | Nullable | Description |
|------------|-----------|-------------|---------|----------|-------------|
| `id` | VARCHAR(36) | PRIMARY KEY | - | NO | Unique identifier for the feedback record (UUID v4) |
| `todo_id` | VARCHAR(36) | NOT NULL, FOREIGN KEY | - | NO | Reference to the todo this feedback relates to |
| `estimated_minutes` | INTEGER | NOT NULL | - | NO | The estimated time in minutes (from AI) |
| `actual_minutes` | INTEGER | NULL | `NULL` | YES | The actual time taken in minutes (user-provided) |
| `created_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | `CURRENT_TIMESTAMP` | NO | When the feedback was created (UTC timezone) |

### Indexes

| Index Name | Type | Columns | Purpose |
|------------|------|---------|---------|
| `estimation_feedback_pkey` | PRIMARY KEY | `id` | Unique identifier |
| `idx_estimation_feedback_todo_id` | INDEX | `todo_id` | Fast lookups by todo |
| `idx_estimation_feedback_created_at` | INDEX | `created_at` | Time-based analysis |

### Constraints

| Constraint Name | Type | Description |
|----------------|------|-------------|
| `estimation_feedback_pkey` | PRIMARY KEY | Ensures `id` is unique |
| `fk_estimation_feedback_todo_id` | FOREIGN KEY | References `todos.id` |

### Business Rules

1. **Positive Values**: Both `estimated_minutes` and `actual_minutes` must be positive integers
2. **Accuracy Calculation**: Accuracy can be calculated as: `(estimated_minutes - actual_minutes) / estimated_minutes`

---

## OUTBOX

**Table Name**: `outbox`  
**Purpose**: Reliable event publishing pattern for domain events.  
**Phase**: 2 (Planned)  
**Status**: Not yet implemented

### Field Definitions

| Field Name | Data Type | Constraints | Default | Nullable | Description |
|------------|-----------|-------------|---------|----------|-------------|
| `id` | VARCHAR(36) | PRIMARY KEY | - | NO | Unique identifier for the outbox record (UUID v4) |
| `event_type` | VARCHAR(128) | NOT NULL, INDEX | - | NO | Type of domain event (e.g., "TodoCreated", "TodoCompleted") |
| `payload` | TEXT | NOT NULL | - | NO | JSON-encoded event payload |
| `created_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | `CURRENT_TIMESTAMP` | NO | When the event was created (UTC timezone) |
| `processed_at` | TIMESTAMP WITH TIME ZONE | NULL | `NULL` | YES | When the event was successfully processed (UTC timezone) |
| `status` | VARCHAR(20) | NOT NULL, CHECK IN ('PENDING','PROCESSED','FAILED') | `'PENDING'` | NO | Current processing status of the event |

### Indexes

| Index Name | Type | Columns | Purpose |
|------------|------|---------|---------|
| `outbox_pkey` | PRIMARY KEY | `id` | Unique identifier |
| `idx_outbox_status_created` | COMPOSITE INDEX | `(status, created_at)` | Efficient querying of pending events |
| `idx_outbox_event_type` | INDEX | `event_type` | Filtering by event type |

### Constraints

| Constraint Name | Type | Description |
|----------------|------|-------------|
| `outbox_pkey` | PRIMARY KEY | Ensures `id` is unique |
| `outbox_status_check` | CHECK | `status` must be one of: 'PENDING', 'PROCESSED', 'FAILED' |

### Business Rules

1. **Payload Format**: The `payload` field must contain valid JSON
2. **Status Transitions**: Events start as 'PENDING', then transition to 'PROCESSED' or 'FAILED'
3. **Processing**: Events are processed asynchronously by a separate outbox processor
4. **Idempotency**: Event processing should be idempotent

---

## Change Log

### Version 1.0.0 (2024-01-XX)
- Initial data dictionary created
- Documented TODOS table (Phase 1)
- Documented planned tables for Phase 2 (CATEGORIES, ESTIMATION_FEEDBACK, OUTBOX)

---

## Notes for Maintainers

1. **When adding new fields**: Update the field definitions table, indexes, constraints, and business rules
2. **When modifying existing fields**: Update the change log and version number
3. **When adding new tables**: Create a new section following the same structure
4. **Migration tracking**: Link to Flyway migration scripts when available
5. **Business rules**: Keep business rules synchronized with application code and validation logic

