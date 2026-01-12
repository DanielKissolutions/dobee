package com.dobee.server.infrastructure.todo;

import com.dobee.server.application.ports.TodoRepository;
import com.dobee.server.domain.todo.Todo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class JpaTodoRepositoryAdapter implements TodoRepository {

    private final SpringDataTodoJpaRepository jpa;

    public JpaTodoRepositoryAdapter(SpringDataTodoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Todo save(Todo todo) {
        TodoEntity entity = toEntity(todo);
        TodoEntity saved = jpa.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Todo> findById(String id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<Todo> findByOwner(String ownerId, int page, int size) {
        return jpa.findByOwnerId(ownerId, PageRequest.of(page, size, Sort.by("id").ascending()))
            .map(this::toDomain)
            .getContent();
    }

    private TodoEntity toEntity(Todo t) {
        TodoEntity e = new TodoEntity();
        e.setId(t.getId());
        e.setOwnerId(t.getOwnerId());
        e.setTitle(t.getTitle());
        e.setCompleted(t.isCompleted());
        e.setScheduledDate(t.getScheduledDate());
        e.setEstimatedMinutes(t.getEstimatedMinutes());
        e.setPriority(t.getPriority());
        e.setVersion(t.getVersion());
        e.setCreatedAt(t.getCreatedAt());
        e.setUpdatedAt(t.getUpdatedAt());
        return e;
    }

    private Todo toDomain(TodoEntity e) {
        return new Todo(
            e.getId(),
            e.getOwnerId(),
            e.getTitle(),
            e.isCompleted(),
            e.getScheduledDate(),
            e.getEstimatedMinutes(),
            e.getPriority(),
            e.getVersion(),
            e.getCreatedAt(),
            e.getUpdatedAt()
        );
    }
}


