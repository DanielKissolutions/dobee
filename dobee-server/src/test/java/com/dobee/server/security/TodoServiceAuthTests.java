package com.dobee.server.security;

import com.dobee.server.todo.TodoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class TodoServiceAuthTests {

    @Autowired
    private TodoService service;

    @Test
    @WithMockUser(username = "alice", roles = {"USER"})
    void userCanViewOwnTodos() {
        service.getTodosForOwner("alice");
    }

    @Test
    @WithMockUser(username = "bob", roles = {"USER"})
    void userCannotViewOthersTodos() {
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
            () -> service.getTodosForOwner("alice"));
    }
}


