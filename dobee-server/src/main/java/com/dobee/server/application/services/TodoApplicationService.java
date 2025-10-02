package com.dobee.server.application.services;

import com.dobee.server.application.ports.TodoRepository;
import com.dobee.server.domain.todo.Todo;
import com.dobee.server.domain.todo.TodoCreated;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import static com.dobee.server.config.CacheConfig.TODO_LIST_CACHE;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoApplicationService {

    private final TodoRepository repository;
    private final ApplicationEventPublisher events;

    public TodoApplicationService(TodoRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Transactional
    @CacheEvict(value = TODO_LIST_CACHE, key = "#ownerId")
    public Todo create(String ownerId, String title) {
        Todo todo = new Todo(UUID.randomUUID().toString(), ownerId, title, false, 0);
        repository.save(todo);
        events.publishEvent(new TodoCreated(todo.getId(), ownerId));
        return todo;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = TODO_LIST_CACHE, key = "#ownerId")
    public List<Todo> list(String ownerId, int page, int size) {
        return repository.findByOwner(ownerId, page, size);
    }
}


