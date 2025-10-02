package com.dobee.server.domain.todo;

import java.util.Objects;

// Domain model is persistence-agnostic
public class Todo {

    private final String id;
    private final String ownerId;
    private String title;
    private boolean completed;
    private long version;

    public Todo(String id, String ownerId, String title, boolean completed, long version) {
        this.id = Objects.requireNonNull(id);
        this.ownerId = Objects.requireNonNull(ownerId);
        this.title = Objects.requireNonNull(title);
        this.completed = completed;
        this.version = version;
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
        this.title = Objects.requireNonNull(title);
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }
}


