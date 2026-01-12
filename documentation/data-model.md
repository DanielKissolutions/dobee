# Data Model Design

## Overview
This document defines the data model for Dobee, following persistence rules and business requirements.

## Entity Descriptions

### TODOS (Phase 1 - Current)
**Purpose**: Core entity storing user tasks with day-based organization and AI-powered time estimates.

The `todos` table represents individual tasks created by users. Each todo is associated with a specific day (`scheduled_date`) for day-based navigation and organization. Tasks can have AI-generated time estimates (`estimated_minutes`) to help users plan their day. The entity includes audit columns (`created_at`, `updated_at`) for tracking changes and optimistic locking (`version`) for concurrent update handling.

### CATEGORIES (Phase 2 - Planned)
**Purpose**: User-defined categories for organizing todos with custom color coding.

Categories allow users to group and organize their todos by theme or context (e.g., "Work", "Personal", "Health"). Each category belongs to a specific user and can have an associated color code for visual distinction in the UI.

### ESTIMATION_FEEDBACK (Phase 2 - Planned)
**Purpose**: Track AI estimation accuracy to improve the estimation model over time.

This entity stores feedback about AI-generated time estimates by comparing estimated vs. actual completion times. This data feeds into the AI learning loop to continuously improve estimation accuracy. Each feedback record is linked to a specific todo.

### OUTBOX (Phase 2 - Planned)
**Purpose**: Reliable event publishing pattern for domain events.

The outbox table implements the transactional outbox pattern to ensure reliable delivery of domain events. Events are written to the outbox within the same transaction as domain changes, then published asynchronously by a separate process. This prevents dual-write issues and ensures event delivery even if the publishing process fails.

## ERD Diagram

```mermaid
erDiagram
    TODOS {
        string id PK
        string owner_id
        string title
        boolean completed
        date scheduled_date
        int estimated_minutes
        string priority
        long version
        timestamp created_at
        timestamp updated_at
    }

    CATEGORIES {
        string id PK
        string owner_id
        string name
        string color_code
        timestamp created_at
    }

    ESTIMATION_FEEDBACK {
        string id PK
        string todo_id FK
        int estimated_minutes
        int actual_minutes
        timestamp created_at
    }

    OUTBOX {
        string id PK
        string event_type
        text payload
        timestamp created_at
        timestamp processed_at
        string status
    }

    TODOS ||--o| CATEGORIES : has_category
    TODOS ||--o{ ESTIMATION_FEEDBACK : has_feedback
```

**Legend:**
- `PK` = Primary Key
- `FK` = Foreign Key
- **TODOS** (Phase 1 - Current): Core todo entity with all essential fields
- **CATEGORIES** (Phase 2): For organizing todos by category
- **ESTIMATION_FEEDBACK** (Phase 2): Track AI estimation accuracy
- **OUTBOX** (Phase 2): Reliable event publishing pattern

## Entities

### 1. `todos` - Core Todo Entity

**Purpose**: Core entity storing user tasks with day-based organization and AI-powered time estimates.

The `todos` table represents individual tasks created by users. Each todo is associated with a specific day (`scheduled_date`) for day-based navigation and organization. Tasks can have AI-generated time estimates (`estimated_minutes`) to help users plan their day. The entity includes audit columns (`created_at`, `updated_at`) for tracking changes and optimistic locking (`version`) for concurrent update handling.

#### Fields

| Field | Type | Constraints | Default | Notes |
|-------|------|-------------|---------|-------|
| `id` | VARCHAR(36) | PRIMARY KEY | - | UUID v4 |
| `owner_id` | VARCHAR(128) | NOT NULL, INDEX | - | User identifier (from auth system) |
| `title` | VARCHAR(512) | NOT NULL | - | Task title |
| `completed` | BOOLEAN | NOT NULL | false | Completion status |
| `scheduled_date` | DATE | NOT NULL, INDEX | - | Date for day-based organization |
| `estimated_minutes` | INTEGER | NULL | NULL | AI-estimated duration in minutes |
| `priority` | VARCHAR(10) | NOT NULL, CHECK IN ('HIGH','MEDIUM','LOW') | 'MEDIUM' | Task priority level |
| `version` | BIGINT | NOT NULL | 0 | Optimistic locking version |
| `created_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | CURRENT_TIMESTAMP | Creation timestamp (UTC) |
| `updated_at` | TIMESTAMP WITH TIME ZONE | NOT NULL | CURRENT_TIMESTAMP | Last update timestamp (UTC) |

#### Indexes
- Primary key: `id`
- Index on `owner_id` for user queries
- Index on `scheduled_date` for day-based queries
- Composite index on `(owner_id, scheduled_date)` for efficient day queries
- Index on `created_at` for sorting/ordering

#### Constraints
- `priority` must be one of: HIGH, MEDIUM, LOW
- `title` cannot be empty (application-level validation)
- `estimated_minutes` must be positive when not NULL (application-level validation)

#### Design Decisions
1. **scheduled_date (DATE)**: Used for day-based organization. Simpler than DATETIME since we only care about the day, not time.
2. **estimated_minutes (NULLABLE)**: Allows todos to exist before AI estimation completes. NULL means "not yet estimated".
3. **priority (VARCHAR with CHECK)**: Simple enum for now. Can migrate to separate table later if needed.
4. **Audit columns (UTC)**: All timestamps stored in UTC per persistence rules.
5. **version (BIGINT)**: For optimistic locking to handle concurrent updates.

#### Sample Queries

```sql
-- Get todos for a specific user and date
SELECT * FROM todos 
WHERE owner_id = ? AND scheduled_date = ? 
ORDER BY created_at ASC;

-- Get todos for a date range (for navigation)
SELECT * FROM todos 
WHERE owner_id = ? AND scheduled_date BETWEEN ? AND ?
ORDER BY scheduled_date ASC, created_at ASC;

-- Count todos per day (for progress tracking)
SELECT scheduled_date, 
       COUNT(*) as total,
       COUNT(*) FILTER (WHERE completed = true) as completed
FROM todos
WHERE owner_id = ?
GROUP BY scheduled_date;
```

## Future Entities (Phase 2+)

### 2. `categories` (Planned)

**Purpose**: User-defined categories for organizing todos with custom color coding.

Categories allow users to group and organize their todos by theme or context (e.g., "Work", "Personal", "Health"). Each category belongs to a specific user and can have an associated color code for visual distinction in the UI.

### 3. `estimation_feedback` (Planned)

**Purpose**: Track AI estimation accuracy to improve the estimation model over time.

This entity stores feedback about AI-generated time estimates by comparing estimated vs. actual completion times. This data feeds into the AI learning loop to continuously improve estimation accuracy. Each feedback record is linked to a specific todo.

### 4. `outbox` (Planned)

**Purpose**: Reliable event publishing pattern for domain events.

The outbox table implements the transactional outbox pattern to ensure reliable delivery of domain events. Events are written to the outbox within the same transaction as domain changes, then published asynchronously by a separate process. This prevents dual-write issues and ensures event delivery even if the publishing process fails.

### 5. `todo_estimations` (Alternative Approach)
If we need history of estimation changes, could store as separate table instead of single `estimated_minutes` field.

## Migration Strategy

Following persistence rules:
- All migrations are immutable (never edit applied scripts)
- Use expand-contract pattern for schema changes
- Backward-compatible changes when possible
- Non-null defaults for new required columns
