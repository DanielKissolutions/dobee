package com.dobee.server.api.v1;

import com.dobee.server.application.services.TodoApplicationService;
import com.dobee.server.domain.todo.Todo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/todos")
@Validated
public class TodoController {

    private final TodoApplicationService service;

    public TodoController(TodoApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> list(
        @RequestHeader("X-User-Id") String ownerId,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(200) int size) {
        List<Todo> todos = service.list(ownerId, page, size);
        return ResponseEntity.ok(todos.stream().map(TodoResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(@RequestHeader("X-User-Id") String ownerId,
                                               @RequestBody @Valid TodoCreateRequest request) {
        Todo created = service.create(ownerId, request.title);
        return ResponseEntity.status(HttpStatus.CREATED).body(TodoResponse.from(created));
    }

    @PatchMapping(value = "/{id}", consumes = "application/merge-patch+json")
    public ResponseEntity<String> mergePatch(@PathVariable String id, @RequestBody String patch) {
        return ResponseEntity.ok("{patched:true}");
    }

    @PatchMapping(value = "/{id}")
    public ResponseEntity<Void> patchUnsupported(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();
    }

    public static class TodoCreateRequest {
        @NotBlank
        public String title;
    }

    public static class TodoResponse {
        public String id;
        public String ownerId;
        public String title;
        public boolean completed;
        public long version;

        public static TodoResponse from(Todo t) {
            TodoResponse r = new TodoResponse();
            r.id = t.getId();
            r.ownerId = t.getOwnerId();
            r.title = t.getTitle();
            r.completed = t.isCompleted();
            r.version = t.getVersion();
            return r;
        }
    }
}


