package com.dobee.server.infrastructure.todo;

import com.dobee.server.application.ports.TodoRepository;
import com.dobee.server.domain.todo.Todo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryTodoRepository implements TodoRepository {

    private final Map<String, Todo> storage = new ConcurrentHashMap<>();

    @Override
    public Todo save(Todo todo) {
        storage.put(todo.getId(), todo);
        return todo;
    }

    @Override
    public Optional<Todo> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Todo> findByOwner(String ownerId, int page, int size) {
        List<Todo> all = new ArrayList<>();
        for (Todo t : storage.values()) {
            if (t.getOwnerId().equals(ownerId)) {
                all.add(t);
            }
        }
        int from = Math.min(page * size, all.size());
        int to = Math.min(from + size, all.size());
        return all.subList(from, to);
    }
}


