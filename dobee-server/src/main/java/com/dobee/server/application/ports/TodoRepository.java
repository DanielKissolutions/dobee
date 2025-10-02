package com.dobee.server.application.ports;

import com.dobee.server.domain.todo.Todo;
import java.util.List;
import java.util.Optional;

public interface TodoRepository {
    Todo save(Todo todo);
    Optional<Todo> findById(String id);
    List<Todo> findByOwner(String ownerId, int page, int size);
}


