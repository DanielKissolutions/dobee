package com.dobee.server.domain.todo;

public class TodoCreated {
    private final String todoId;
    private final String ownerId;

    public TodoCreated(String todoId, String ownerId) {
        this.todoId = todoId;
        this.ownerId = ownerId;
    }

    public String getTodoId() {
        return todoId;
    }

    public String getOwnerId() {
        return ownerId;
    }
}


