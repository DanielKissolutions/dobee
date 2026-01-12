package com.dobee.server.domain.todo;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

// Domain model is persistence-agnostic
public class Todo {

    private final String id;
    private final String ownerId;
    private String title;
    private boolean completed;
    private LocalDate scheduledDate;
    private Integer estimatedMinutes;
    private Priority priority;
    private long version;
    private Instant createdAt;
    private Instant updatedAt;

    public Todo(String id, String ownerId, String title, boolean completed, LocalDate scheduledDate,
                Integer estimatedMinutes, Priority priority, long version, Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.title = Objects.requireNonNull(title);
        if (title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.completed = completed;
        this.scheduledDate = Objects.requireNonNull(scheduledDate);
        this.estimatedMinutes = estimatedMinutes;
        if (estimatedMinutes != null && estimatedMinutes <= 0) {
            throw new IllegalArgumentException("Estimated minutes must be positive if provided");
        }
        this.priority = Objects.requireNonNull(priority);
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        Objects.requireNonNull(title);
        if (title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = Objects.requireNonNull(scheduledDate);
    }

    public Integer getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public void setEstimatedMinutes(Integer estimatedMinutes) {
        if (estimatedMinutes != null && estimatedMinutes <= 0) {
            throw new IllegalArgumentException("Estimated minutes must be positive if provided");
        }
        this.estimatedMinutes = estimatedMinutes;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = Objects.requireNonNull(priority);
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }
}


