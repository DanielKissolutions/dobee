package com.dobee.server.application.services;

import com.dobee.server.application.ports.TodoRepository;
import com.dobee.server.domain.todo.Priority;
import com.dobee.server.domain.todo.Todo;
import com.dobee.server.domain.todo.TodoCreated;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import static com.dobee.server.config.CacheConfig.TODO_LIST_CACHE;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ADD a new comment for testing
/**
 * Application service for managing Todo entities.
 */
@Service
public class TodoApplicationService {

    private final TodoRepository repository;
    private final ApplicationEventPublisher events;

    public TodoApplicationService(TodoRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    /**
     * Creates a new todo item.
     *
     * @param ownerId the todo owner identifier
     * @param title the todo title
     * @return the created todo
     */
    @Transactional
    @CacheEvict(value = TODO_LIST_CACHE, key = "#ownerId")
    public Todo create(String ownerId, String title) {
        Instant now = Instant.now();
        Todo todo = new Todo(
                UUID.randomUUID().toString(),
                ownerId,
                title,
                false,
                LocalDate.now(),
                null,
                Priority.MEDIUM,
                0L,
                now,
                now
        );
        repository.save(todo);
        events.publishEvent(new TodoCreated(todo.getId(), ownerId));
        return todo;
    }

    /**
     * Lists todos for the specified owner.
     *
     * @param ownerId the todo owner identifier
     * @param page the page number
     * @param size the page size
     * @return the list of todos
     */
    @Transactional(readOnly = true)
    @Cacheable(value = TODO_LIST_CACHE, key = "#ownerId")
    public List<Todo> list(String ownerId, int page, int size) {
        return repository.findByOwner(ownerId, page, size);
    }
}


