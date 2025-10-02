package com.dobee.server.todo;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class TodoService {

    @PreAuthorize("hasRole('USER') and @auth.canView(#ownerId)")
    public String getTodosForOwner(String ownerId) {
        // placeholder implementation
        return "[]";
    }
}


