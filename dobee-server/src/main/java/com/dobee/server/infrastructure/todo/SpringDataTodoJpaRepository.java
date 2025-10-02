package com.dobee.server.infrastructure.todo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataTodoJpaRepository extends JpaRepository<TodoEntity, String> {
    Page<TodoEntity> findByOwnerId(String ownerId, Pageable pageable);
}


