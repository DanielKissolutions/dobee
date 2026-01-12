package com.dobee.server.application.services;

import com.dobee.server.application.ports.TodoRepository;
import com.dobee.server.domain.todo.Priority;
import com.dobee.server.domain.todo.Todo;
import com.dobee.server.domain.todo.TodoCreated;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TodoApplicationServiceTest {

    private TodoRepository repository;
    private ApplicationEventPublisher events;
    private TodoApplicationService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TodoRepository.class);
        events = Mockito.mock(ApplicationEventPublisher.class);
        service = new TodoApplicationService(repository, events);
    }

    @Test
    void create_shouldPersistTodoAndPublishEvent() {
        when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String ownerId = "owner-123";
        String title = "My first task";

        Todo result = service.create(ownerId, title);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertTrue(result.getId().length() > 0);
        assertEquals(ownerId, result.getOwnerId());
        assertEquals(title, result.getTitle());
        assertTrue(!result.isCompleted());
        assertEquals(0, result.getVersion());

        ArgumentCaptor<Todo> todoCaptor = ArgumentCaptor.forClass(Todo.class);
        verify(repository, times(1)).save(todoCaptor.capture());
        Todo saved = todoCaptor.getValue();
        assertEquals(result.getId(), saved.getId());
        assertEquals(ownerId, saved.getOwnerId());
        assertEquals(title, saved.getTitle());

        ArgumentCaptor<TodoCreated> eventCaptor = ArgumentCaptor.forClass(TodoCreated.class);
        verify(events, times(1)).publishEvent(eventCaptor.capture());
        TodoCreated published = eventCaptor.getValue();
        assertEquals(result.getId(), published.getTodoId());
        assertEquals(ownerId, published.getOwnerId());
    }

    @Test
    void create_shouldGenerateDifferentIdsForDifferentCalls() {
        when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Todo first = service.create("owner-123", "Task A");
        Todo second = service.create("owner-123", "Task B");

        assertNotNull(first.getId());
        assertNotNull(second.getId());
        assertNotEquals(first.getId(), second.getId());

        verify(repository, times(2)).save(any(Todo.class));
        verify(events, times(2)).publishEvent(any(TodoCreated.class));
    }

    @Test
    void create_shouldPropagateRepositoryExceptionsAndNotPublishEvent() {
        when(repository.save(any(Todo.class)))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.create("owner-123", "Task that triggers error"));

        assertEquals("DB error", ex.getMessage());
        verify(repository, times(1)).save(any(Todo.class));
        verify(events, never()).publishEvent(any());
    }

    @Test
    void create_shouldPropagateEventPublisherExceptions() {
        when(repository.save(any(Todo.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.doThrow(new RuntimeException("Event error"))
                .when(events)
                .publishEvent(any(TodoCreated.class));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.create("owner-123", "Task with event error"));

        assertEquals("Event error", ex.getMessage());
        verify(repository, times(1)).save(any(Todo.class));
        verify(events, times(1)).publishEvent(any(TodoCreated.class));
    }

    @Test
    void list_shouldReturnTodosFromRepository() {
        String ownerId = "owner-123";
        int page = 0;
        int size = 10;

        Instant now = Instant.parse("2024-01-01T00:00:00Z");
        List<Todo> todos = List.of(
                new Todo("id-1", ownerId, "Task 1", false, LocalDate.now(), 30,
                        Priority.MEDIUM, 0L, now, now),
                new Todo("id-2", ownerId, "Task 2", true, LocalDate.now(), 45,
                        Priority.HIGH, 1L, now, now)
        );

        when(repository.findByOwner(ownerId, page, size)).thenReturn(todos);

        List<Todo> result = service.list(ownerId, page, size);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(todos, result);

        verify(repository, times(1)).findByOwner(ownerId, page, size);
    }

    @Test
    void list_shouldReturnEmptyListWhenRepositoryReturnsNoTodos() {
        String ownerId = "owner-123";
        int page = 1;
        int size = 10;

        when(repository.findByOwner(ownerId, page, size)).thenReturn(List.of());

        List<Todo> result = service.list(ownerId, page, size);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(repository, times(1)).findByOwner(ownerId, page, size);
    }

    @Test
    void list_shouldForwardPagingArguments() {
        String ownerId = "owner-123";
        int page = 2;
        int size = 5;

        Instant now = Instant.parse("2024-01-01T00:00:00Z");
        List<Todo> todos = List.of(
                new Todo("id-3", ownerId, "Task 3", false, LocalDate.now(), 15,
                        Priority.LOW, 0L, now, now)
        );
        when(repository.findByOwner(ownerId, page, size)).thenReturn(todos);

        List<Todo> result = service.list(ownerId, page, size);

        assertEquals(todos, result);
        verify(repository, times(1)).findByOwner(eq(ownerId), eq(page), eq(size));
    }

    @Test
    void list_shouldPropagateRepositoryExceptions() {
        String ownerId = "owner-123";
        int page = 0;
        int size = 10;

        when(repository.findByOwner(ownerId, page, size))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.list(ownerId, page, size));

        assertEquals("DB error", ex.getMessage());
        verify(repository, times(1)).findByOwner(ownerId, page, size);
    }
}


